package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.BdQuestion;
import com.example.projetcertitrack.backend.entity.CategorieQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BdQuestionRepository extends JpaRepository<BdQuestion, Long> {
    // Utile pour filtrer les questions par catégorie dans l'interface
    Optional<BdQuestion> findByTexteAndCategorieQuestion(String texte, CategorieQuestion categorieQuestion);

    @Query("SELECT DISTINCT q FROM BdQuestion q " +
            "LEFT JOIN FETCH q.reponses " +
            "LEFT JOIN FETCH q.categorieQuestion")
    List<BdQuestion> findAllOptimized();
    // Optionnel : si vous voulez filtrer par le NOM de la catégorie directement
    Optional<BdQuestion> findByTexteAndCategorieQuestion_Nom(String texte, String nomCat);
}