package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.EtatSessionExamen;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SessionExamenRepository extends JpaRepository<SessionExamen, Long> {
    boolean existsByModulesAutorises_IdAndEtatIn(Long moduleTenantId, List<EtatSessionExamen> etats);

    @Query("SELECT COUNT(s) > 0 FROM SessionExamen s JOIN s.modulesAutorises m " +
            "WHERE m.id IN :moduleIds " +
            "AND s.id <> :currentSessionId " +
            "AND s.etat IN :activeStates")
    boolean existsByModulesInOtherActiveSessions(
            @Param("moduleIds") List<Long> moduleIds,
            @Param("currentSessionId") Long currentId,
            @Param("activeStates") List<EtatSessionExamen> states
    );

}
