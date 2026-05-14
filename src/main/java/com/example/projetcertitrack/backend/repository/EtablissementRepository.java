package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Etablissement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EtablissementRepository extends JpaRepository<Etablissement, Long> {
    List<Etablissement> findByTenant_IdTenant(Long idTenant);
    long countByTenant_IdTenant(Long tenantId);
    /*@Query("SELECT e FROM Etablissement e WHERE e.statut = true AND e.tenant.statut = true")
    List<Etablissement> findActiveEtablissementsWithActiveTenant();*/

    // Dans EtablissementRepository.java
    @Query("SELECT e FROM Etablissement e WHERE e.statut = true AND e.tenant.statut = true AND e.tenant.idTenant = :tenantId")
    List<Etablissement> findActiveByTenant(@Param("tenantId") Long tenantId);
    boolean existsByIdEtabAndTenant_IdTenant(Long idEtab, Long idTenant);

    boolean existsByIdEtabAndUtilisateursIsNotEmpty(Long id);

    boolean existsByIdEtabAndSessionsExamensIsNotEmpty(Long id);

    boolean existsByIdEtabAndSpecialitesIsNotEmpty(Long id);
}
