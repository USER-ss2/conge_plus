package com.congeplus.congesplus.workflow;

import com.congeplus.congesplus.model.*;
import com.congeplus.congesplus.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class ManagerDecisionDelegate implements JavaDelegate {

    private final DemandeCongeRepository congeRepository;

    @Override
    @Transactional
    public void execute(DelegateExecution execution) {
        UUID congeId = UUID.fromString((String) execution.getVariable("congeId"));
        String decision = (String) execution.getVariable("decisionManager"); 
        
        DemandeConge conge = congeRepository.findById(congeId)
            .orElseThrow(() -> new RuntimeException("Demande introuvable"));

        if ("true".equals(decision)) {
            conge.setStatus(Status.APPROVED);
        } else {
            conge.setStatus(Status.REJECTED);
        }
        execution.setVariable("decisionManager", decision);
    }
}