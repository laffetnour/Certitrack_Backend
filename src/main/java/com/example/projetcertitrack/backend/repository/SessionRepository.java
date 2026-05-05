/*package com.example.projetcertitrack.backend.repository;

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

    @Query("SELECT s FROM Session s JOIN s.modulesTenants m WHERE m.id = :moduleId " +
            "AND s.dateDebut <= :dateFin AND s.dateFin >= :dateDebut")
    List<Session> findConflictsForModule(@Param("moduleId") Long moduleId,
                                         @Param("dateFin") Date dateFin,
                                         @Param("dateDebut") Date dateDebut);




}*/



package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Session;
import com.example.projetcertitrack.backend.entity.EtatSession;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {

    // On utilise JOIN car modulesTenants est maintenant une List
    @Query("SELECT s FROM Session s JOIN s.modulesTenants m WHERE m.id = :moduleTenantId")
    List<Session> findByModuleTenantId(@Param("moduleTenantId") Long moduleTenantId);

    List<Session> findByEtat(EtatSession etat);

    // Correction de la requête qui faisait planter l'application :
    // On joint la liste des modules, puis on accède au tenant
    @Query("SELECT DISTINCT s FROM Session s JOIN s.modulesTenants m WHERE m.tenant.idTenant = :tenantId")
    List<Session> findByTenantId(@Param("tenantId") Long tenantId);

    // Correction pour la recherche de conflits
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