package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.EtatSessionExamen;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SessionExamenRepository extends JpaRepository<SessionExamen, Long> {
    /*boolean existsByModulesAutorises_IdAndEtatIn(Long moduleTenantId, List<EtatSessionExamen> etats);*/

    /*@Query("SELECT COUNT(s) > 0 FROM SessionExamen s JOIN s.modulesAutorises m " +
            "WHERE m.id IN :moduleIds " +
            "AND s.id <> :currentSessionId " +
            "AND s.etat IN :activeStates")
    boolean existsByModulesInOtherActiveSessions(
            @Param("moduleIds") List<Long> moduleIds,
            @Param("currentSessionId") Long currentId,
            @Param("activeStates") List<EtatSessionExamen> states
    );*/


    // 🔥 Récupérer les sessions appartenant uniquement aux établissements de l'admin
    //List<SessionExamen> findByEtablissement_IdEtabIn(List<Long> etablissementIds);

    // Modifier aussi la vérification de doublons pour qu'elle ne cherche que dans le même établissement
   /* @Query("SELECT COUNT(s) > 0 FROM SessionExamen s JOIN s.modulesAutorises m " +
            "WHERE m.id IN :moduleIds " +
            "AND s.etablissement.idEtab = :etabId " + // Filtre par établissement
            "AND s.id <> :currentSessionId " +
            "AND s.etat IN :activeStates")
    boolean existsByModulesInOtherActiveSessions(
            @Param("moduleIds") List<Long> moduleIds,
            @Param("etabId") Long etabId,
            @Param("currentSessionId") Long currentId,
            @Param("activeStates") List<EtatSessionExamen> states
    );*/



    //boolean existsByModuleAutorise_IdAndEtatIn(Long moduleTenantId, List<EtatSessionExamen> etats);
    boolean existsByModule_IdModuleAndEtatIn(Long idModule, List<EtatSessionExamen> etats);

    /*@Query("SELECT COUNT(s) > 0 FROM SessionExamen s " +
            "WHERE s.moduleAutorise.id = :moduleId " +
            "AND s.etablissement.idEtab = :etabId " +
            "AND s.id <> :currentSessionId " +
            "AND s.etat IN :activeStates")
    boolean existsByModuleInOtherActiveSessions(
            @Param("moduleId") Long moduleId,
            @Param("etabId") Long etabId,
            @Param("currentSessionId") Long currentId,
            @Param("activeStates") List<EtatSessionExamen> states
    );*/

    List<SessionExamen> findByEtablissement_IdEtabIn(List<Long> etablissementIds);

    // Dans le fichier SessionExamenRepository.java
    @Query("""
    SELECT s FROM SessionExamen s 
    WHERE s.module.idModule = :idMod 
    AND s.etablissement.idEtab = :idEtab 
    AND s.etat = com.example.projetcertitrack.backend.entity.EtatSessionExamen.EN_COURS
""")
    Optional<SessionExamen> findAvailableSession(
            @Param("idMod") Long idMod,
            @Param("idEtab") Long idEtab
    );


}
