package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Session;
import com.example.projetcertitrack.backend.entity.EtatSession;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long>
{

    @Query("SELECT s FROM Session s JOIN s.modulesTenants m WHERE m.id = :moduleTenantId")
    List<Session> findByModuleTenantId(@Param("moduleTenantId") Long moduleTenantId);

    List<Session> findByEtat(EtatSession etat);

    @Query("SELECT DISTINCT s FROM Session s JOIN s.modulesTenants m WHERE m.tenant.idTenant = :tenantId")
    List<Session> findByTenantId(@Param("tenantId") Long tenantId);

    @Query("SELECT s FROM Session s JOIN s.modulesTenants m WHERE m.id = :moduleTenantId " +
            "AND s.dateDebut <= :dateFin AND s.dateFin >= :dateDebut")
    List<Session> findConflictsForModule(
            @Param("moduleTenantId") Long moduleTenantId,
            @Param("dateFin") Date dateFin,
            @Param("dateDebut") Date dateDebut);



    @Query("SELECT s FROM Session s JOIN s.modulesTenants m WHERE m.tenant.idTenant = :tenantId AND s.etat = :etat")
    List<Session> findSessionsByTenantAndEtat(@Param("tenantId") Long tenantId, @Param("etat") EtatSession etat);

    @Query("SELECT DISTINCT s FROM Session s JOIN s.modulesTenants m WHERE s.etat = :etat AND m.tenant.idTenant = :tenantId")
    List<Session> findByEtatAndModuleTenant_Tenant_IdTenant(
            @Param("etat") EtatSession etat,
            @Param("tenantId") Long tenantId
    );

    @Query("SELECT s FROM Session s JOIN s.modulesTenants mt WHERE mt.id = :moduleTenantId AND s.etat = :etat")
    Optional<Session> findActiveSessionByModuleTenantId(@Param("moduleTenantId") Long moduleTenantId, @Param("etat") EtatSession etat);


    long countByEtat(EtatSession etat);
}