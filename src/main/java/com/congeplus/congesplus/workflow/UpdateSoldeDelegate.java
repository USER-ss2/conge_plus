package com.congeplus.congesplus.workflow;

import com.congeplus.congesplus.model.*;
import com.congeplus.congesplus.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UpdateSoldeDelegate implements JavaDelegate {

    private final SoldeRepository soldeRepository;
    private final DemandeCongeRepository congeRepository;

    @Override
    @Transactional
    public void execute(DelegateExecution execution) {
        UUID congeId = UUID.fromString((String) execution.getVariable("congeId"));

        DemandeConge conge = congeRepository.findById(congeId)
            .orElseThrow(() -> new RuntimeException("Demande introuvable"));

        UUID userId = conge.getEmployee().getId();
        int idType = conge.getCategorie().getId();

        Solde solde = soldeRepository.findByUserIdAndCategorieId(userId, idType)
            .orElseThrow(() -> new RuntimeException("Solde non trouvé"));

        long nbJoursDemandes = ChronoUnit.DAYS.between(conge.getStartDate(), conge.getEndDate()) + 1;
        int nouveauSolde = solde.getSolde() - (int) nbJoursDemandes;

        if (nouveauSolde < 0) {
            throw new RuntimeException("Solde insuffisant");
        }

        solde.setSolde(nouveauSolde);
        soldeRepository.save(solde);
    }
}
