package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.dto.StatDTO;
import com.example.projetcertitrack.backend.entity.Candidat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidatRepository extends JpaRepository<Candidat, Long> {
    @Query("SELECT c FROM Candidat c WHERE LOWER(c.emailProfessionnel) = LOWER(:email)")
    Optional<Candidat> findByEmailProfessionnel(@Param("email") String email);

    @Query("SELECT new com.example.projetcertitrack.backend.dto.StatDTO(m.nom, COUNT(i)) " +
            "FROM Inscription i " +
            "JOIN i.moduleTenant mt " +
            "JOIN mt.module m " +        // On rejoint l'entité Module pour avoir le nom
            "JOIN i.candidat c " +
            //"JOIN c.etablissements e " +
            "JOIN c.etablissement e " +
            "WHERE e.idEtab = :idEtab " +
            "GROUP BY m.nom")             // On groupe par le nom du module
    List<StatDTO> countInscriptionsByModule(@Param("idEtab") Long idEtab);

    /*@Query("SELECT new com.example.projetcertitrack.backend.dto.StatDTO(s.nom, COUNT(c)) " +
            "FROM Specialite s " +
            "JOIN s.etablissements e " +
            "LEFT JOIN Utilisateur c ON c.specialite = s AND c.role = 'CANDIDAT' " +
            "WHERE e.idEtab = :idEtab " +
            "GROUP BY s.nom")
    List<StatDTO> countInscriptionsBySpecialite(@Param("idEtab") Long idEtab);*/

        @Query("""
    SELECT new com.example.projetcertitrack.backend.dto.StatDTO(s.nom, COUNT(c))
    FROM Specialite s
    JOIN s.etablissements e
    LEFT JOIN Candidat c ON c.specialite = s
    WHERE e.idEtab = :idEtab
    GROUP BY s.nom
    """)
        List<StatDTO> countInscriptionsBySpecialite(@Param("idEtab") Long idEtab);

    List<Candidat> findBySpecialite_IdSpecialiteAndEtablissement_IdEtab(
            Long specialiteId,
            Long idEtab
    );
    }

