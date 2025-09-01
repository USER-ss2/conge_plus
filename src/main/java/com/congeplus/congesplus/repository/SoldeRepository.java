package com.congeplus.congesplus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import com.congeplus.congesplus.model.*;
public interface SoldeRepository extends JpaRepository<Solde, Long> {
    Optional<Solde> findByUserIdAndCategorieId(UUID userId, Integer categorieId);
}
