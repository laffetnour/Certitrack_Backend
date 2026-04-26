package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Candidat;
import com.example.projetcertitrack.backend.entity.Epreuve;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EpreuveRepository extends JpaRepository<Epreuve, Long> {
    boolean existsByCandidatAndSession(Candidat candidat, Session session);


    boolean existsByCandidatAndSessionAndModuleTenant(Candidat candidat, Session session, ModuleTenant moduleTenant);
    List<Epreuve> findByCandidat_IdUtilisateur(Long idCandidat);


    //ajouter
    @Query("""
            SELECT e FROM Epreuve e
            WHERE e.candidat.idUtilisateur = :candidatId
            AND e.session.id = :sessionId
            AND e.moduleTenant.id = :moduleTenantId
            """)
    Optional<Epreuve> findEpreuve(
            Long candidatId,
            Long sessionId,
            Long moduleTenantId
    );

}