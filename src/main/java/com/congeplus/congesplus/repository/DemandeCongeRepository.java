package com.congeplus.congesplus.repository;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.*;
import com.congeplus.congesplus.model.*;
@SuppressWarnings("null")

public interface DemandeCongeRepository extends JpaRepository<DemandeConge, UUID> {
    List<DemandeConge> findByEmployeeId(UUID userId);
    Optional<DemandeConge> findById(UUID Id);

    List<DemandeConge> findAll();
}