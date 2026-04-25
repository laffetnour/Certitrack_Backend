package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Candidat;
import com.example.projetcertitrack.backend.entity.Inscription;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    boolean existsByCandidatAndSession(Candidat candidat, Session session);
    // Dans InscriptionRepository.java
    List<Inscription> findByCandidat_IdUtilisateur(Long userId);
    long countByCandidatIdUtilisateur(Long idCandidat);

    boolean existsByCandidatAndSessionAndModuleTenant(Candidat candidat, Session session, ModuleTenant moduleTenant);

}