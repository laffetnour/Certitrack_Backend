package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Session;
import com.example.projetcertitrack.backend.entity.EtatSession;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findByModuleTenantId(Long moduleTenantId);

    List<Session> findByEtat(EtatSession etat);

    @Query("SELECT s FROM Session s WHERE s.moduleTenant.tenant.idTenant = :tenantId")
    List<Session> findByTenantId(@Param("tenantId") Long tenantId);

    List<Session> findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long moduleTenantId, Date dateFin, Date dateDebut);

    List<Session> findByEtatAndModuleTenant_Tenant_IdTenant(
            EtatSession etat,
            Long tenantId
    );


}