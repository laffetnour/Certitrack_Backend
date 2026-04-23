package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Candidat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CandidatRepository extends JpaRepository<Candidat, Long> {
    @Query("SELECT c FROM Candidat c WHERE LOWER(c.emailProfessionnel) = LOWER(:email)")
    Optional<Candidat> findByEmailProfessionnel(@Param("email") String email);
    //boolean existsByIdentifiantSpecifique(String identifiantSpecifique);
}