package com.example.projetcertitrack.backend.controller;



import com.example.projetcertitrack.backend.dto.UpdateUserRequest;
import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import jakarta.transaction.Transactional;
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

    @Autowired
    private InscriptionRepository inscriptionRepository;

    @Autowired
    private  SpecialiteModuleRepository specialiteModuleRepository;

    @GetMapping("/admins")
    public ResponseEntity<List<UserReponse>> getAllAdmins() {

        return ResponseEntity.ok(utilisateurRepository.findByRole(Role.adminEtab)
                .stream().map(this::mapToResponse).collect(Collectors.toList()));
    }

    @GetMapping("/tenants-admins")
    public ResponseEntity<List<UserReponse>> getTenantAdmins() {

        return ResponseEntity.ok(utilisateurRepository.findByRole(Role.adminTenant)
                .stream().map(this::mapToResponse).collect(Collectors.toList()));
    }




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


        long totalTenants = tenantRepository.count();


        long totalEtablissements = etablissementRepository.count();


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

        tenant.setStatut(true);
        return ResponseEntity.ok(tenantRepository.save(tenant));
    }

    @PutMapping("/tenant/{id}")
    public ResponseEntity<Tenant> updateTenant(@PathVariable Long id, @RequestBody Tenant tenantDetails) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant non trouvé"));

        tenant.setNom(tenantDetails.getNom());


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



    /*@DeleteMapping("/tenant/{id}")
    @Transactional
    public ResponseEntity<Void> deleteTenant(@PathVariable Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant non trouvé"));


        List<Utilisateur> utilisateurs = utilisateurRepository.findByTenant(tenant);

        for (Utilisateur user : utilisateurs) {

            if (user instanceof Candidat candidat) {
                if (candidat.getInscriptions() != null) {
                    inscriptionRepository.deleteAll(candidat.getInscriptions());
                }
            }


            user.getEtablissements().clear();
            utilisateurRepository.save(user); // Synchronise la table de jointure
        }


        utilisateurRepository.deleteAll(utilisateurs);


        if (tenant.getEtablissements() != null) {
            etablissementRepository.deleteAll(tenant.getEtablissements());
        }


        tenantRepository.delete(tenant);

        return ResponseEntity.noContent().build();
    }*/

    @DeleteMapping("/tenant/{id}")
    @Transactional
    public ResponseEntity<Void> deleteTenant(@PathVariable Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant non trouvé"));

        // 1. Nettoyage des établissements et leurs dépendances
        List<Etablissement> etabs = tenant.getEtablissements();
        if (etabs != null) {
            for (Etablissement etab : etabs) {
                // Nettoyage de SpecialiteModule via le Repository
                etab.getSpecialites().forEach(spec ->
                        specialiteModuleRepository.deleteBySpecialiteId(spec.getIdSpecialite())
                );

                // Dissociation manuelle des utilisateurs (table de jointure ManyToMany)
                etab.getUtilisateurs().clear();
                etablissementRepository.saveAndFlush(etab); // Force la mise à jour SQL
            }
            etablissementRepository.deleteAllInBatch(etabs);
        }

        // 2. Nettoyage des utilisateurs
        List<Utilisateur> utilisateurs = utilisateurRepository.findByTenant(tenant);
        for (Utilisateur user : utilisateurs) {
            if (user instanceof Candidat candidat && candidat.getInscriptions() != null) {
                inscriptionRepository.deleteAll(candidat.getInscriptions());
            }
        }
        utilisateurRepository.deleteAllInBatch(utilisateurs);

        // 3. Suppression finale
        tenantRepository.delete(tenant);

        return ResponseEntity.noContent().build();
    }




    @PutMapping("/tenants/activate-bulk")
    public ResponseEntity<Void> activateTenants(@RequestBody List<Long> ids) {
        List<Tenant> tenants = tenantRepository.findAllById(ids);
        tenants.forEach(t -> t.setStatut(true));
        tenantRepository.saveAll(tenants);
        return ResponseEntity.ok().build();
    }


    @PutMapping("/tenants/deactivate-bulk")
    public ResponseEntity<Void> deactivateTenants(@RequestBody List<Long> ids) {
        List<Tenant> tenants = tenantRepository.findAllById(ids);
        tenants.forEach(t -> t.setStatut(false));
        tenantRepository.saveAll(tenants);
        return ResponseEntity.ok().build();
    }



    @PostMapping("/tenants/delete-bulk")
    @Transactional
    public ResponseEntity<Void> deleteTenants(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            deleteTenant(id);
        }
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
                .nomTenant(user.getTenant() != null ? user.getTenant().getNom() : "N/A")
                .build();
    }

    @GetMapping("/tenant-admins/filter")
    public ResponseEntity<List<UserReponse>> getTenantAdminsFiltered(
            @RequestParam(required = false) Boolean statut,
            @RequestParam(required = false) Long tenantId) {

        List<Utilisateur> admins = utilisateurRepository.findByRole(Role.adminTenant);

        if (statut != null) {
            admins = admins.stream().filter(a -> a.isStatut() == statut).collect(Collectors.toList());
        }

        if (tenantId != null) {
            admins = admins.stream()
                    .filter(a -> a.getTenant() != null && a.getTenant().getIdTenant().equals(tenantId))
                    .collect(Collectors.toList());
        }

        List<UserReponse> response = admins.stream().map(this::mapToResponse).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }


    @GetMapping("/tenant-admins/filter-tenant-status")
    public ResponseEntity<List<UserReponse>> getAdminsByTenantStatus(
            @RequestParam(required = false) Boolean tenantStatut,
            @RequestParam(required = false) Boolean adminStatut,
            @RequestParam(required = false) Long tenantId) {

        List<Utilisateur> admins = utilisateurRepository.findByRole(Role.adminTenant);


        if (tenantStatut != null) {
            admins = admins.stream()
                    .filter(a -> a.getTenant() != null && a.getTenant().isStatut() == tenantStatut)
                    .collect(Collectors.toList());
        }


        if (adminStatut != null) {
            admins = admins.stream().filter(a -> a.isStatut() == adminStatut).collect(Collectors.toList());
        }


        if (tenantId != null) {
            admins = admins.stream()
                    .filter(a -> a.getTenant() != null && a.getTenant().getIdTenant().equals(tenantId))
                    .collect(Collectors.toList());
        }

        List<UserReponse> response = admins.stream().map(this::mapToResponse).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }



    @PutMapping("/users/activate-bulk")
    public ResponseEntity<Void> activateUsers(@RequestBody List<Long> ids) {
        List<Utilisateur> users = utilisateurRepository.findAllById(ids);
        users.forEach(u -> u.setStatut(true));
        utilisateurRepository.saveAll(users);
        return ResponseEntity.ok().build();
    }


    @PutMapping("/users/deactivate-bulk")
    public ResponseEntity<Void> deactivateUsers(@RequestBody List<Long> ids) {
        List<Utilisateur> users = utilisateurRepository.findAllById(ids);
        users.forEach(u -> u.setStatut(false));
        utilisateurRepository.saveAll(users);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/users/delete-bulk")
    public ResponseEntity<Void> deleteUsers(@RequestBody List<Long> ids) {
        utilisateurRepository.deleteAllById(ids);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update-user")
    public ResponseEntity<?> updateUser(@RequestBody Utilisateur userDetails) {
        // 1. Récupérer l'utilisateur existant par son ID
        Utilisateur user = utilisateurRepository.findById(userDetails.getIdUtilisateur())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // 2. Mettre à jour les champs (nom, prenom, et surtout la photo)
        user.setNom(userDetails.getNom());
        user.setPrenom(userDetails.getPrenom());
        user.setPhoto(userDetails.getPhoto()); // Assure-toi que le champ 'photo' est en TEXT/LONGTEXT en BDD

        // 3. Sauvegarder
        utilisateurRepository.save(user);

        return ResponseEntity.ok(user);
    }
}