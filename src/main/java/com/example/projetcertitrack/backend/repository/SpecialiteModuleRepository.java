package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.SpecialiteModule;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecialiteModuleRepository extends JpaRepository<SpecialiteModule, Long> {


    @Query("SELECT sm FROM SpecialiteModule sm WHERE sm.specialite.idSpecialite = :specId")
    List<SpecialiteModule> findBySpecialiteId(@Param("specId") Long specId);

    // Utilise idSpecialite (pour Specialite) et id (pour ModuleTenant)
    @Query("SELECT COUNT(sm) > 0 FROM SpecialiteModule sm " +
            "WHERE sm.specialite.idSpecialite = :specId " +
            "AND sm.moduleTenant.id = :modId")
    boolean existsBySpecAndModule(@Param("specId") Long specId, @Param("modId") Long modId);

    @Modifying
    @Query("DELETE FROM SpecialiteModule sm WHERE sm.moduleTenant.id = :moduleTenantId")
    void deleteByModuleTenant_Id(Long moduleTenantId);

    @Modifying
    @Transactional
    @Query("UPDATE SpecialiteModule sm SET sm.modeAffichage = :mode " +
            "WHERE sm.specialite.idSpecialite = :specId")
    void updateModeBySpecialiteId(@Param("specId") Long specId, @Param("mode") String mode);


    @Query("SELECT sm FROM SpecialiteModule sm " +
            "JOIN sm.specialite s " +
            "JOIN s.etablissements e " +
            "WHERE e.idEtab = :idEtab")
    List<SpecialiteModule> findByEtablissementId(@Param("idEtab") Long idEtab);

    @Modifying
    @Transactional
    @Query("DELETE FROM SpecialiteModule sm WHERE sm.specialite.idSpecialite = :specId")
    void deleteBySpecialiteId(@Param("specId") Long specId);


    @Modifying
    @Query("DELETE FROM SpecialiteModule sm WHERE sm.moduleTenant.id = :mtId")
    void deleteByModuleTenantId(@Param("mtId") Long mtId);




}