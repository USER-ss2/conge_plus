package com.congeplus.congesplus.workflow;

import com.congeplus.congesplus.model.*;
import com.congeplus.congesplus.repository.*;
import com.congeplus.congesplus.service.EmailService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ValidateCongeRequestDelegate implements JavaDelegate {

    private final DemandeCongeRepository congeRepository;
    private final SoldeRepository soldeRepository;
    private final CategorieRepository categorieRepository;
@Autowired
    private final EmailService emailService;
    @Override
    @Transactional
    public void execute(DelegateExecution execution) throws Exception {
        UUID congeId = UUID.fromString((String) execution.getVariable("congeId"));
        Optional<DemandeConge> optionalConge = congeRepository.findById(congeId);

        if (optionalConge.isEmpty()) {
            throw new RuntimeException("Demande introuvable");
        }

        DemandeConge conge = optionalConge.get();
        UUID userId = conge.getEmployee().getId();
        int idType = conge.getCategorie().getId();

        Solde solde = soldeRepository.findByUserIdAndCategorieId(userId, idType)
                .orElseThrow(() -> new RuntimeException("Solde non trouvé"));

        Categorie categorie = categorieRepository.findById(idType)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée"));

        long nbJoursDemandés = ChronoUnit.DAYS.between(conge.getStartDate(), conge.getEndDate()) + 1;

        boolean conforme = (nbJoursDemandés <= solde.getSolde())
                && (nbJoursDemandés <= categorie.getMaxJours())
                && !conge.getStartDate().isAfter(conge.getEndDate());

        if (conge.getEmployee().getManager() != null) {
            execution.setVariable("managerId", conge.getEmployee().getManager().getId().toString());
        }
        execution.setVariable("estValide", conforme);
        String décision; 
        if (!conforme) {
            décision = "rejetée";
            emailService.sendEmail(conge.getEmployee().getEmail(), décision);
        } 
        congeRepository.save(conge);
    }
}
