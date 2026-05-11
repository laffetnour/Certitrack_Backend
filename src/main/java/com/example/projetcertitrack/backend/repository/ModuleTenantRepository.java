package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Tenant;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ModuleTenantRepository extends JpaRepository<ModuleTenant, Long> {

    // Vérifie si la liaison existe déjà en base
    @Query("SELECT COUNT(mt) > 0 FROM ModuleTenant mt WHERE mt.tenant.idTenant = :tId AND mt.module.idModule = :mId")
    boolean existsByTenantAndModule(@Param("tId") Long tenantId, @Param("mId") Long moduleId);

    // Récupère tous les modules d'un tenant
    @Query("SELECT mt FROM ModuleTenant mt WHERE mt.tenant.idTenant = :tId")
    List<ModuleTenant> findByTenantId(@Param("tId") Long tenantId);

   /* @Modifying
    @Transactional
    @Query("DELETE FROM ModuleTenant mt WHERE mt.id = :id")
    void forceDeleteById(@Param("id") Long id);*/

    //ajouter
    @Query("SELECT mt FROM ModuleTenant mt WHERE mt.tenant.idTenant = :tId AND mt.estActif = true")
    List<ModuleTenant> findActiveByTenantId(@Param("tId") Long tenantId);


    @Query("SELECT mt FROM ModuleTenant mt WHERE mt.tenant.idTenant = :tId AND mt.estActif = true AND mt.avecTest = true")
    List<ModuleTenant> findActiveWithTest(@Param("tId") Long tenantId);

    // Dans ModuleTenantRepository.java
    @Query("SELECT mt FROM ModuleTenant mt " +
            "LEFT JOIN FETCH mt.specialiteModules sm " + // On force la récupération des liaisons
            "LEFT JOIN FETCH sm.specialite " +           // On force la récupération du nom de la spécialité
            "WHERE mt.tenant.idTenant = :tenantId")
    List<ModuleTenant> findByTenantIdWithSpecs(@Param("tenantId") Long tenantId);


    List<ModuleTenant> findByTenant(Tenant tenant);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM module_tenant WHERE id = :id", nativeQuery = true)
    void forceDeleteModuleTenantById(@Param("id") Long id);
}