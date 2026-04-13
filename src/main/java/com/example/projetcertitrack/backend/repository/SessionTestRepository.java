package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.EtatSession;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SessionTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface SessionTestRepository extends JpaRepository<SessionTest, Long> {

    List<SessionTest> findByModuleTenantId(Long moduleTenantId);

    List<SessionTest> findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long moduleTenantId, Date dateDebut, Date dateFin);

    List<SessionTest> findByEtat(EtatSession etat);

    //ajouter

    @Query("SELECT s FROM SessionTest s WHERE s.moduleTenant.tenant.idTenant = :tenantId")
    List<SessionTest> findByTenantId(@Param("tenantId") Long tenantId);


}