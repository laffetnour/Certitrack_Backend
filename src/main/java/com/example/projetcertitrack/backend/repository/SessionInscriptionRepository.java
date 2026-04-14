package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.SessionInscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SessionInscriptionRepository extends JpaRepository<SessionInscription, Long> {


    @Query("SELECT s FROM SessionInscription s " +
            "JOIN FETCH s.moduleTenant mt " +
            "JOIN FETCH mt.module m " +
            "JOIN FETCH mt.tenant t " +
            "WHERE t.idTenant = :tenantId")
    List<SessionInscription> findByTenantId(@Param("tenantId") Long tenantId);

    // Pour le candidat (sessions dont la date est valide)
    @Query("SELECT s FROM SessionInscription s WHERE s.moduleTenant.id = :mtId " +
            "AND CURRENT_TIMESTAMP BETWEEN s.dateDebutInsc AND s.dateFinInsc")
    List<SessionInscription> findActiveByModuleTenant(@Param("mtId") Long mtId);

    List<SessionInscription> findByModuleTenantId(Long moduleTenantId);

    @Query("SELECT s FROM SessionInscription s " +
            "WHERE s.moduleTenant.id = :moduleTenantId " +
            "AND s.dateFinInsc >= :nouvelleDateDebut")
    List<SessionInscription> findCollidingSessions(@Param("moduleTenantId") Long moduleTenantId,
                                                   @Param("nouvelleDateDebut") LocalDateTime nouvelleDateDebut);

    @Query("SELECT s FROM SessionInscription s " +
            "WHERE s.moduleTenant.id = :moduleTenantId " +
            "AND s.dateFinInsc >= :nouvelleDateDebut " +
            "AND s.id != :currentId") // On exclut la session qu'on est en train de modifier
    List<SessionInscription> findCollidingSessionsExcludingSelf(
            @Param("moduleTenantId") Long moduleTenantId,
            @Param("nouvelleDateDebut") LocalDateTime nouvelleDateDebut,
            @Param("currentId") Long currentId);
}