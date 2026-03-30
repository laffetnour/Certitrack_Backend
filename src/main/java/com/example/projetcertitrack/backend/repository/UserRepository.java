package com.example.projetcertitrack.backend.repository;


import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<Utilisateur, Long> {
    //Optional<Utilisateur> findByUtilisateur(String username);
    //List<Utilisateur> findByRoleAndNomEtablissement(com.example.projetcertitrack.backend.entity.Role role, String nomEtablissement);
    Optional<Utilisateur> findByEmailProfessionnel(String emailProfessionnel);
    List<Utilisateur> findByRoleAndEtablissements_Nom(Role role, String nomEtablissement);
    List<Utilisateur> findByRoleAndEtablissements_IdEtab(Role role, Long idEtablissement);
    boolean existsByEmailProfessionnel(String emailProfessionnel);
    //ajouter--
    List<Utilisateur> findByRoleAndSpecialite_IdSpecialite(Role role, Long specialiteId);

    List<Utilisateur> findByRole(Role role);

    List<Utilisateur> findByRoleAndSpecialite_IdSpecialiteAndEtablissements_IdEtab(
            Role role,
            Long specialiteId,
            Long idEtab
    );
    List<Utilisateur> findByRoleAndTenant_IdTenant(Role role, Long tenantId);
    long countByRoleAndTenant_IdTenant(Role role, Long tenantId);
    // Dans UserRepository.java
    // Dans UserRepository.java
    long countByRoleAndEtablissements_IdEtab(Role role, Long idEtab);
    List<Utilisateur> findByTenant(Tenant tenant);



}