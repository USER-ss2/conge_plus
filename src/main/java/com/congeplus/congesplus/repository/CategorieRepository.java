package com.congeplus.congesplus.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.congeplus.congesplus.model.*;

public interface CategorieRepository extends JpaRepository<Categorie, Integer> {
     Optional<Categorie> findById(Integer categorieId);

}