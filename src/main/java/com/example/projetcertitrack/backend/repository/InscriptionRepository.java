package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Candidat;
import com.example.projetcertitrack.backend.entity.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    List<Inscription> findByCandidat_IdUtilisateur(Long idCandidat);
/*
    // Vérifier si le candidat est déjà inscrit pour éviter les doublons
    boolean existsByCandidat_IdUtilisateurAndSessionInscription_Id(Long idCandidat, Long sessionId);*/

    // ✅ CORRECT : on utilise "session"
    boolean existsByCandidat_IdUtilisateurAndSession_Id(Long idCandidat, Long sessionId);
}