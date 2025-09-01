package com.congeplus.congesplus.service;

import org.springframework.stereotype.Service;

import com.congeplus.congesplus.repository.*;
import com.congeplus.congesplus.dto.DemandeCongeRequest;
import com.congeplus.congesplus.model.*;

import java.time.LocalDate;
import java.util.*;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DemandeCongeService {
    private final DemandeCongeRepository DemandeCongeRepository;
    private final SoldeRepository soldeRepository;
    private final CategorieRepository categorieRepository;
    private final UserRepository userRepository;


    public DemandeConge createRequest(DemandeCongeRequest request, String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Categorie categorie = categorieRepository.findById(request.getId_type())
            .orElseThrow(() -> new RuntimeException("Type de congé invalide"));

        DemandeConge demande = new DemandeConge();
        demande.setStartDate(request.getDateDebut());
        demande.setEndDate(request.getDateFin());
        demande.setCategorie(categorie);
        demande.setEmployee(user);
        demande.setSubmissionDate(LocalDate.now());
        demande.setStatus(Status.PENDING); 

        return DemandeCongeRepository.save(demande);
    }

    public List<DemandeConge> getRequestsForUser(UUID userId) {
        return DemandeCongeRepository.findByEmployeeId(userId);
    }

    public boolean hasSufficientSolde(UUID userId, Integer categorieId, int requestedDays) {
        Solde solde = soldeRepository.findByUserIdAndCategorieId(userId, categorieId)
                                     .orElseThrow(() -> new RuntimeException("Solde non trouvé"));
        return solde.getSolde() >= requestedDays;
    }

    public void deductSolde(UUID userId, Integer categorieId, int days) {
        Solde solde = soldeRepository.findByUserIdAndCategorieId(userId, categorieId)
                .orElseThrow(() -> new RuntimeException("Solde non trouvé"));
        solde.setSolde(solde.getSolde() - days);
        soldeRepository.save(solde);
    }
    
    public DemandeConge updateRequest(UUID requestId, DemandeConge updatedRequest) {
        DemandeConge existingRequest = DemandeCongeRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        if (updatedRequest.getCategorie() != null && updatedRequest.getCategorie().getId() != null) {
            Categorie categorie = categorieRepository.findById(updatedRequest.getCategorie().getId())
                    .orElseThrow(() -> new RuntimeException("Catégorie non trouvée"));
            existingRequest.setCategorie(categorie);
        }

        existingRequest.setStartDate(updatedRequest.getStartDate());
        existingRequest.setEndDate(updatedRequest.getEndDate());
        existingRequest.setCategorie(updatedRequest.getCategorie());
        return DemandeCongeRepository.save(existingRequest);
    }

    public void cancelRequest(UUID requestId) {
        DemandeConge request = DemandeCongeRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        request.setStatus(Status.CANCELED);
        DemandeCongeRepository.save(request);
    }

    public List<DemandeConge> getAllRequests() {
        return DemandeCongeRepository.findAll();
    }

    public DemandeConge validerDemande(UUID id, Status statut) {
    DemandeConge demande = DemandeCongeRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

    if (demande.getStatus() != Status.PENDING) {
        throw new IllegalStateException("La demande a déjà été traitée.");
    }
    demande.setStatus(statut);
    return DemandeCongeRepository.save(demande);
}
}
