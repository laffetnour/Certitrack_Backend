package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.EtatSessionExamen;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SessionExamenRepository extends JpaRepository<SessionExamen, Long> {

    List<SessionExamen> findByEtablissement_IdEtabIn(List<Long> etablissementIds);

    @Query("""
    SELECT s FROM SessionExamen s 
    WHERE s.module.idModule = :idMod 
    AND s.etablissement.idEtab = :idEtab 
    AND s.etat = com.example.projetcertitrack.backend.entity.EtatSessionExamen.EN_COURS
""")
    List<SessionExamen> findAvailableSessions(
            @Param("idMod") Long idMod,
            @Param("idEtab") Long idEtab
    );


}
