package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecialiteRepository extends JpaRepository<Specialite, Long> {


    List<Specialite> findByEtablissements_IdEtab(Long idEtab);

    long countByEtablissements_IdEtab(Long idEtab);

}