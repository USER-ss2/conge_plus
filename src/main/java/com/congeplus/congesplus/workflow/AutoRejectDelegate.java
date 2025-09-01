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
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AutoRejectDelegate implements JavaDelegate {

    private final DemandeCongeRepository congeRepository;
    @Autowired
    private final EmailService emailService;
    @Override
    @Transactional
    public void execute(DelegateExecution execution) {
        UUID congeId = UUID.fromString((String) execution.getVariable("congeId"));

        DemandeConge conge = congeRepository.findById(congeId)
            .orElseThrow(() -> new RuntimeException("Demande introuvable"));
        User employe = conge.getEmployee(); 
        if (conge.getStatus() == Status.PENDING || conge.getStatus() == Status.CANCELED) {
            conge.setStatus(Status.REJECTED);
            congeRepository.save(conge);
        }
        String décision = "rejetée";
        emailService.sendEmail(employe.getEmail(), décision);

    }
}

