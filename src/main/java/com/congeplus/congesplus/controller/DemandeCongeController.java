
package com.congeplus.congesplus.controller;

import com.congeplus.congesplus.dto.DemandeCongeRequest;
import com.congeplus.congesplus.model.DemandeConge;
import com.congeplus.congesplus.model.Status;
import com.congeplus.congesplus.model.User;
import com.congeplus.congesplus.repository.*;

import com.congeplus.congesplus.service.DemandeCongeService;
import com.congeplus.congesplus.service.EmailService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.task.Task;

import java.util.Map;

@RestController
@RequestMapping("/conges")
@RequiredArgsConstructor
public class DemandeCongeController {
    
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DemandeCongeRepository demandeCongeRepository;
@Autowired
    private final EmailService emailService;

    private final DemandeCongeService demandeCongeService;
    private final RuntimeService runtimeService;
    private final TaskService taskService;

    
    @PostMapping("/create")
    public ResponseEntity<DemandeConge> createDemande(@AuthenticationPrincipal UserDetails currentUser,
            @RequestBody DemandeCongeRequest request) {
        User user = userRepository.findByEmail(currentUser.getUsername()).orElseThrow();
        String email = user.getEmail(); 
        DemandeConge demande = demandeCongeService.createRequest(request, email);
        
        runtimeService.startProcessInstanceByKey("process_demande_conge", 
            Map.of(
                "congeId", demande.getId().toString(),
                "employeeId", user.getId().toString(),
                "managerId", user.getManager() != null ? user.getManager().getId().toString() : ""
            ));


        return ResponseEntity.ok(demande);
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<DemandeConge> editDemande(@PathVariable UUID id, @RequestBody DemandeConge demande) {
        DemandeConge updated = demandeCongeService.updateRequest(id, demande);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteDemande(@PathVariable UUID id) {
        demandeCongeService.cancelRequest(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DemandeConge>> getDemandesByUser(
        @AuthenticationPrincipal UserDetails currentUser,
        @PathVariable UUID userId) {

        Optional<User> authenticatedUser = userRepository.findByEmail(currentUser.getUsername());
    
        if (authenticatedUser.isEmpty() || !authenticatedUser.get().getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); 
        }

        List<DemandeConge> demandes = demandeCongeService.getRequestsForUser(userId);
        return ResponseEntity.ok(demandes);
    }

    @GetMapping("/all")
    public List<DemandeConge> getAllDemandes() {
        return demandeCongeService.getAllRequests();
    }
    @PutMapping("/valider/{id}")
    public ResponseEntity<DemandeConge> validerDemande(@AuthenticationPrincipal UserDetails currentUser,@PathVariable UUID id,@RequestParam("demande_status") Status statut) {
     User manager = userRepository.findByEmail(currentUser.getUsername())
        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

    DemandeConge demande = demandeCongeRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

    User employe = demande.getEmployee(); 

    if (employe.getManager() == null || !employe.getManager().getId().equals(manager.getId())) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); 
    }

    if (demande.getStatus() != Status.PENDING) {
        throw new IllegalStateException("La demande a déjà été traitée.");
    }


   Task task = taskService.createTaskQuery()
    .processDefinitionKey("process_demande_conge")
    .processVariableValueEquals("congeId", demande.getId().toString())
    .taskAssignee(manager.getId().toString())
    .singleResult();

    if (task == null) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }
    demande.setStatus(statut);

    Map<String, Object> variables = new HashMap<>();
    variables.put("decisionManager", statut == Status.APPROVED);

    taskService.complete(task.getId(), variables);

    demandeCongeRepository.save(demande);
    String décision;
    if (statut == Status.APPROVED) {
        décision = "approuvée";
    } else {
        décision = "rejetée";
    }
    emailService.sendEmail(employe.getEmail(), décision);

    return ResponseEntity.ok(demande);

}
}

