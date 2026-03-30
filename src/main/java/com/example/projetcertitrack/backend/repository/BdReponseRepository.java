package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.BdReponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BdReponseRepository extends JpaRepository<BdReponse, Long> {
    // Récupérer toutes les réponses d'une question spécifique
    List<BdReponse> findByQuestionIdQuestion(Long idQuestion);
}