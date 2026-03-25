package com.example.projetcertitrack.backend.controller;



import com.example.projetcertitrack.backend.dto.UpdateUserRequest;
import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.TenantRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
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

    @Autowired
    private PasswordEncoder passwordEncoder;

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

    // --- À AJOUTER POUR LA GESTION DES COMPTES ADMINS ---

    // Remplacez votre méthode createUser par celle-ci
    @PostMapping("/user")
    public ResponseEntity<Utilisateur> createUser(@RequestBody java.util.Map<String, Object> payload) {
        Utilisateur user = new Utilisateur();
        user.setNom((String) payload.get("nom"));
        user.setPrenom((String) payload.get("prenom"));
        user.setEmailProfessionnel((String) payload.get("username"));
        user.setMotDePasse(passwordEncoder.encode((String) payload.get("password")));
        user.setDateNais(java.time.LocalDate.parse((String) payload.get("dateNais")));
        user.setRole(Role.adminTenant);
        user.setStatut(true);

        // Liaison avec le Tenant via l'ID
        if (payload.get("tenantId") != null) {
            Long tenantId = Long.valueOf(payload.get("tenantId").toString());
            tenantRepository.findById(tenantId).ifPresent(user::setTenant);
        }

        return ResponseEntity.ok(utilisateurRepository.save(user));
    }
    @PutMapping("/user/{id}")
    public ResponseEntity<Utilisateur> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        Utilisateur user = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmailProfessionnel(request.getUsername());
        user.setDateNais(request.getDateNais());

        // Mise à jour du Tenant
        if (request.getTenantId() != null) {
            tenantRepository.findById(request.getTenantId()).ifPresent(user::setTenant);
        }

        return ResponseEntity.ok(utilisateurRepository.save(user));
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



    @GetMapping("/tenants")
    public ResponseEntity<List<Tenant>> getAllTenants() {
        return ResponseEntity.ok(tenantRepository.findAll());
    }

    @PostMapping("/tenant")
    public ResponseEntity<Tenant> createTenant(@RequestBody Tenant tenant) {
        // Par défaut, un nouveau tenant est actif
        tenant.setStatut(true);
        return ResponseEntity.ok(tenantRepository.save(tenant));
    }

    @PutMapping("/tenant/{id}")
    public ResponseEntity<Tenant> updateTenant(@PathVariable Long id, @RequestBody Tenant tenantDetails) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant non trouvé"));

        tenant.setNom(tenantDetails.getNom());
        // On ne modifie pas forcément le statut ici si vous avez une méthode toggle dédiée

        return ResponseEntity.ok(tenantRepository.save(tenant));
    }

    @PutMapping("/tenant/{id}/status")
    public ResponseEntity<Void> toggleTenantStatus(@PathVariable Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant non trouvé"));
        tenant.setStatut(!tenant.isStatut());
        tenantRepository.save(tenant);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tenant/{id}")
    public ResponseEntity<Void> deleteTenant(@PathVariable Long id) {
        tenantRepository.deleteById(id);
        return ResponseEntity.noContent().build();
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
                .nomEtablissement(user.getTenant() != null ? user.getTenant().getNom() : "N/A")
                .build();
    }
}