package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecialiteRepository extends JpaRepository<Specialite, Long> {

    // récupérer les spécialités d'un établissement
    List<Specialite> findByEtablissements_IdEtab(Long idEtab);

}