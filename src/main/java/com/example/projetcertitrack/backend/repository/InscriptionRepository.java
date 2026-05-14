package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.dto.ModuleStatDTO;
import com.example.projetcertitrack.backend.entity.Candidat;
import com.example.projetcertitrack.backend.entity.Inscription;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    boolean existsByCandidatAndSession(Candidat candidat, Session session);
    // Dans InscriptionRepository.java
    List<Inscription> findByCandidat_IdUtilisateur(Long userId);
    long countByCandidatIdUtilisateur(Long idCandidat);

    boolean existsByCandidatAndSessionAndModuleTenant(Candidat candidat, Session session, ModuleTenant moduleTenant);

    //ajouter


   /* @Query("""
        SELECT i FROM Inscription i
        JOIN i.session s
        JOIN i.candidat c
        WHERE c.tenant.idTenant = :tenantId
        AND s.etat = com.example.projetcertitrack.backend.entity.EtatSession.cloturee
        AND (:sessionId IS NULL OR s.id = :sessionId)
        AND (:dateDebut IS NULL OR s.dateDebut >= :dateDebut)
        AND (:dateFin IS NULL OR s.dateFin <= :dateFin)
        """)
    List<Inscription> findForAdmin(
            @Param("tenantId") Long tenantId,
            @Param("sessionId") Long sessionId,
            @Param("dateDebut") Date dateDebut,
            @Param("dateFin") Date dateFin
    );*/
   @Query("""
    SELECT i FROM Inscription i
    JOIN i.session s
    JOIN i.candidat c
    WHERE c.tenant.idTenant = :tenantId
    AND s.etat = com.example.projetcertitrack.backend.entity.EtatSession.cloturee

    AND (:sessionId IS NULL OR s.id = :sessionId)

    AND (:dateDebut IS NULL OR DATE(s.dateDebut) = DATE(:dateDebut))
    AND (:dateFin IS NULL OR DATE(s.dateFin) = DATE(:dateFin))
""")
   List<Inscription> findForAdmin(
           @Param("tenantId") Long tenantId,
           @Param("sessionId") Long sessionId,
           @Param("dateDebut") Date dateDebut,
           @Param("dateFin") Date dateFin
   );


   //ajoutergmetrix
   Optional<Inscription> findByCandidatAndSessionAndModuleTenant(
           Candidat candidat,
           Session session,
           ModuleTenant moduleTenant
   );



    @Query("""
    SELECT new com.example.projetcertitrack.backend.dto.ModuleStatDTO(mt.module.nom AS nomModule, COUNT(i) AS totalInscriptions)
    FROM ModuleTenant mt
    LEFT JOIN Inscription i ON i.moduleTenant.id = mt.id
    WHERE mt.tenant.idTenant = :tenantId
    GROUP BY mt.module.nom
    ORDER BY COUNT(i) ASC
""")
    List<ModuleStatDTO> findLeastUsedModulesByTenant(
            @Param("tenantId") Long tenantId,
            Pageable pageable
    );
}