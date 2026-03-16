package com.example.projetcertitrack.backend.controller;



import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.TenantRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/super-admin")
@CrossOrigin(origins = "http://localhost:4200")
public class SuperAdminController {

    @Autowired
    private UserRepository utilisateurRepository;

    @Autowired
    private TenantRepository tenantRepository; // Ajoutez votre Repository pour les Tenants

    @Autowired
    private EtablissementRepository etablissementRepository;

    @GetMapping("/admins")
    public ResponseEntity<List<UserReponse>> getAllAdmins() {

        return ResponseEntity.ok(utilisateurRepository.findByRole(Role.adminEtab)
                .stream().map(this::mapToResponse).collect(Collectors.toList()));
    }

    @GetMapping("/tenants-admins")
    public ResponseEntity<List<UserReponse>> getTenantAdmins() {
        // Récupère les adminTenant (Anciennement Super Admin)
        return ResponseEntity.ok(utilisateurRepository.findByRole(Role.adminTenant)
                .stream().map(this::mapToResponse).collect(Collectors.toList()));
    }

    @DeleteMapping("/user/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        utilisateurRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<java.util.Map<String, Long>> getDashboardStats() {
        java.util.Map<String, Long> stats = new java.util.HashMap<>();

        // 1. Total des entités "Tenant" (et non les admins)
        long totalTenants = tenantRepository.count();

        // 2. Total des "Établissements"
        long totalEtablissements = etablissementRepository.count();

        // 3. Total des utilisateurs avec le rôle Admin Établissement
        long totalAdminsEtab = utilisateurRepository.findByRole(Role.adminEtab).size();

        stats.put("tenants", totalTenants);
        stats.put("etablissements", totalEtablissements);
        stats.put("admins", totalAdminsEtab);

        return ResponseEntity.ok(stats);
    }
    @PutMapping("/user/{id}/status")
    public ResponseEntity<Void> toggleStatus(@PathVariable Long id) {
        Utilisateur user = utilisateurRepository.findById(id).orElseThrow();
        user.setStatut(!user.isStatut());
        utilisateurRepository.save(user);
        return ResponseEntity.ok().build();
    }

    private UserReponse mapToResponse(Utilisateur user) {
        return UserReponse.builder()
                .id(user.getIdUtilisateur())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .username(user.getEmailProfessionnel())
                .role(user.getRole())
                .statut(user.isStatut())
                .dateNais(user.getDateNais())
                .build();
    }
}