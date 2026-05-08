package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.dto.ScoreDTO;
import com.example.projetcertitrack.backend.entity.Candidat;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.ScoreGMetrix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface ScoreGMetrixRepository extends JpaRepository<ScoreGMetrix, Long> {


    @Query("""
        SELECT new com.example.projetcertitrack.backend.dto.ScoreDTO(
            s.id,
            c.nom,
            c.prenom,
            sess.titre,
            m.nom,
            s.nomSimulateur,
            s.score,
            s.scorePercent,
            s.mode,
            s.datePassage
        )
        FROM  ScoreGMetrix s
        JOIN s.inscription i
        JOIN i.candidat c
        JOIN c.etablissements e
        JOIN i.session sess
        JOIN i.moduleTenant mt
        JOIN mt.module m
        WHERE e.idEtab IN :etablissementIds
        AND (:sessionId IS NULL OR sess.id = :sessionId)
        AND (:candidatId IS NULL OR c.idUtilisateur = :candidatId)
        AND (:classroom IS NULL OR s.classroom LIKE %:classroom%)
        """)
    List<ScoreDTO> filterDTO(
            @Param("etablissementIds") List<Long> etablissementIds,
            @Param("sessionId") Long sessionId,
            @Param("candidatId") Long candidatId,
            @Param("classroom") String classroom
    );

    @Query("""
        SELECT s FROM ScoreGMetrix s
        WHERE LOWER(s.inscription.session.titre) LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    List<ScoreGMetrix> findBySessionName(@Param("name") String name);

    /*@Query("SELECT DISTINCT s.inscription.moduleTenant FROM ScoreGMetrix s " +
            "WHERE s.dateImportation = (SELECT MAX(s2.dateImportation) FROM ScoreGMetrix s2)")
    List<ModuleTenant> findModulesFromLastImport();*/

    @Query("SELECT DISTINCT s.inscription.moduleTenant FROM ScoreGMetrix s " +
            "WHERE CAST(s.dateImportation AS date) = (SELECT MAX(CAST(s2.dateImportation AS date)) FROM ScoreGMetrix s2)")
    List<ModuleTenant> findModulesFromLastImport();

   /* @Query("""
    SELECT s FROM ScoreGMetrix s
    JOIN s.candidat c
    JOIN c.etablissements e
    WHERE LOWER(s.inscription.session.titre) LIKE LOWER(CONCAT('%', :name, '%'))
    AND e.idEtab = :etabId
""")
    List<ScoreGMetrix> findBySessionNameAndEtab(
            @Param("name") String name,
            @Param("etabId") Long etabId
    );*/



    /*èèèèèèèè*/

    @Query("""
        SELECT DISTINCT s.inscription.moduleTenant FROM ScoreGMetrix s 
        WHERE s.etablissement.idEtab = :etabId 
        AND CAST(s.dateImportation AS date) = (
            SELECT MAX(CAST(s2.dateImportation AS date)) 
            FROM ScoreGMetrix s2 
            WHERE s2.etablissement.idEtab = :etabId
        )
    """)
    List<ModuleTenant> findModulesFromLastImportByEtab(@Param("etabId") Long etabId);

    @Query("""
        SELECT s FROM ScoreGMetrix s
        WHERE LOWER(s.inscription.session.titre) LIKE LOWER(CONCAT('%', :name, '%'))
        AND s.etablissement.idEtab = :etabId
    """)
    List<ScoreGMetrix> findBySessionNameAndEtab(
            @Param("name") String name,
            @Param("etabId") Long etabId
    );

    boolean existsByCandidatAndNomSimulateurAndDatePassage(
            Candidat candidat,
            String nomSimulateur,
            Date datePassage
    );

    boolean existsByInscription_IdInscription(Long idInscription);

    @Query("SELECT DISTINCT s.inscription.moduleTenant FROM ScoreGMetrix s " +
            "WHERE s.etablissement.idEtab = :etabId " +
            "AND s.dateImportation = (SELECT MAX(s2.dateImportation) FROM ScoreGMetrix s2 WHERE s2.etablissement.idEtab = :etabId)")
    List<ModuleTenant> findModulesFromLastImportByEtablissement(@Param("etabId") Long etabId);


    @Query("SELECT DISTINCT s.inscription.moduleTenant FROM ScoreGMetrix s " +
            "WHERE s.etablissement.idEtab = :etabId " +
            "AND s.dateImportation >= :since")
        // Vérifiez bien que vous avez ces DEUX arguments ici :
    List<ModuleTenant> findModulesImportedSince(
            @Param("etabId") Long etabId,
            @Param("since") LocalDateTime since
    );
}

