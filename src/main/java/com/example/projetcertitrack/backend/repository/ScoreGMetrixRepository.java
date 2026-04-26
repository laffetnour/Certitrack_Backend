package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.dto.ScoreDTO;
import com.example.projetcertitrack.backend.entity.ScoreGMetrix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ScoreGMetrixRepository extends JpaRepository<ScoreGMetrix, Long> {



   /* @Query("""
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
            FROM ScoreGMetrix s
            JOIN s.inscription i
            JOIN i.candidat c
            JOIN i.session sess
            JOIN i.moduleTenant mt
            JOIN mt.module m
            WHERE (:sessionId IS NULL OR sess.id = :sessionId)
            AND (:candidatId IS NULL OR c.idUtilisateur = :candidatId)
            AND (:classroom IS NULL OR s.classroom LIKE %:classroom%)
            """)
    List<ScoreDTO> filterDTO(@Param("tenantId") Long tenantId,
                             @Param("sessionId") Long sessionId,
                             @Param("candidatId") Long candidatId,
                             @Param("classroom") String classroom);*/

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
        FROM ScoreGMetrix s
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


    // 🔥 FILTRE PAR NOM SESSION
    @Query("""
        SELECT s FROM ScoreGMetrix s
        WHERE LOWER(s.inscription.session.titre) LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    List<ScoreGMetrix> findBySessionName(@Param("name") String name);


}