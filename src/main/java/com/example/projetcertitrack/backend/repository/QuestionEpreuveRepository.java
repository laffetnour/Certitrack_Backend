package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.QuestionEpreuve;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionEpreuveRepository extends JpaRepository<QuestionEpreuve, Long> {
    boolean existsByQuestion_IdQuestion(Long idQuestion);
}
