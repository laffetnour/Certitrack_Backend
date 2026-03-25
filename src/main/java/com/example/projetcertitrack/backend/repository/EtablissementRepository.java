package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Etablissement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EtablissementRepository extends JpaRepository<Etablissement, Long> {
    List<Etablissement> findByTenant_IdTenant(Long idTenant);
    long countByTenant_IdTenant(Long tenantId);
}
