package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.CategorieQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategorieQuestionRepository extends JpaRepository<CategorieQuestion, Long> {


    @Query("SELECT DISTINCT c FROM CategorieQuestion c LEFT JOIN FETCH c.questions")
    List<CategorieQuestion> findAllWithQuestions();
    Optional<CategorieQuestion> findByNom(String nom);
    boolean existsByNom(String nom);
}