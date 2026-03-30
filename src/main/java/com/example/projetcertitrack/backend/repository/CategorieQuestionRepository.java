package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.CategorieQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CategorieQuestionRepository extends JpaRepository<CategorieQuestion, Long> {

    // Utilisé pour retrouver la catégorie par son nom lors de l'importation
    Optional<CategorieQuestion> findByNom(String nom);
    boolean existsByNom(String nom);
}