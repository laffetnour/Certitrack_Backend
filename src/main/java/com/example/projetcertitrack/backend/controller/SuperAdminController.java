package com.example.projetcertitrack.backend.controller;



import com.example.projetcertitrack.backend.dto.ModuleStatDTO;
import com.example.projetcertitrack.backend.dto.UpdateUserRequest;
import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import com.example.projetcertitrack.backend.service.DashboardService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/super-admin")
@CrossOrigin(origins = "http://localhost:4200")
public class SuperAdminController {

    @Autowired
    private UserRepository utilisateurRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private EtablissementRepository etablissementRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private InscriptionRepository inscriptionRepository;

    @Autowired
    private  SpecialiteModuleRepository specialiteModuleRepository;

    @Autowired

    private ModuleTenantRepository moduleTenantRepository;

    @Autowired
    private DashboardService dashboardService;
    @Autowired
    private  ReservationExamenRepository reservationRepository;

    @GetMapping("/bottom-modules")
    public ResponseEntity<List<Map<String, Object>>> getBottomModules() {
        return ResponseEntity.ok(dashboardService.getLeastPopularModules());
    }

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
        tenant.setLogo(tenantDetails.getLogo());
        tenant.setBanniere(tenantDetails.getBanniere());

        tenant.setTypeIdentifiant(tenantDetails.getTypeIdentifiant());
        tenant.setLabelIdentifiant(tenantDetails.getLabelIdentifiant());
        tenant.setLongueurIdentifiant(tenantDetails.getLongueurIdentifiant());
        tenant.setFormatIdentifiant(tenantDetails.getFormatIdentifiant());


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
    @Transactional
    public ResponseEntity<?> deleteTenant(@PathVariable Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant non trouvé"));

        // 1. Vérification des établissements
        if (tenant.getEtablissements() != null && !tenant.getEtablissements().isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Interdit : Il y a " + tenant.getEtablissements().size() + " établissement(s) lié(s).");
        }

        // 2. Vérification des modules tenant
        List<ModuleTenant> modules = moduleTenantRepository.findByTenant(tenant);
        if (modules != null && !modules.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT) // 409 Conflict
                    .body("Veuillez supprimer les modules existants dans ce tenant d'abord.");
        }

        // 3. Si on arrive ici, le tenant est vraiment vide
        // On nettoie les utilisateurs restants (Admins tenant par exemple)
        List<Utilisateur> utilisateurs = utilisateurRepository.findByTenant(tenant);
        if (!utilisateurs.isEmpty()) {
            utilisateurRepository.deleteAllInBatch(utilisateurs);
        }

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
    public ResponseEntity<?> deleteTenants(@RequestBody List<Long> ids) {
        int supprimés = 0;
        boolean erreurModules = false;
        boolean erreurEtab = false;

        for (Long id : ids) {

                // On appelle la méthode unitaire (qui elle reste @Transactional)
                ResponseEntity<?> response = deleteTenant(id);

                if (response.getStatusCode() == HttpStatus.NO_CONTENT || response.getStatusCode() == HttpStatus.OK) {
                    supprimés++;
                } else if (response.getStatusCode() == HttpStatus.CONFLICT) {
                    erreurModules = true;
                } else if (response.getStatusCode() == HttpStatus.FORBIDDEN) {
                    erreurEtab = true;
                }

        }
        if (erreurModules) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Certains tenants ont des modules.");
        }
        if (erreurEtab) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Certains tenants ont des établissements.");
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
                .statutTenant(user.getTenant() != null ? user.getTenant().isStatut() : false)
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
        Utilisateur user = utilisateurRepository.findById(userDetails.getIdUtilisateur())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        user.setNom(userDetails.getNom());
        user.setPrenom(userDetails.getPrenom());
        user.setPhoto(userDetails.getPhoto());

        utilisateurRepository.save(user);

        return ResponseEntity.ok(user);
    }

    @GetMapping("/stats/top-flop")
    public ResponseEntity<?> getTopFlop(@RequestParam int annee) {
        List<Object[]> results = reservationRepository.getStatsByYear(annee);

        // 1. Fusionner les données par nom (pour éviter les doublons de session)
        Map<String, AggregatedStat> mergedData = new HashMap<>();
        for (Object[] row : results) {
            String nom = (String) row[0];
            long total = ((Number) row[1]).longValue();
            long reussis = (row[2] != null) ? ((Number) row[2]).longValue() : 0L;

            mergedData.merge(nom, new AggregatedStat(total, reussis), (existing, newData) -> {
                existing.total += newData.total;
                existing.reussis += newData.reussis;
                return existing;
            });
        }

        // 2. Calculer les taux
        List<ModuleStatDTO> allStats = mergedData.entrySet().stream()
                .map(entry -> {
                    double taux = (entry.getValue().total > 0)
                            ? ((double) entry.getValue().reussis / entry.getValue().total) * 100
                            : 0;
                    return new ModuleStatDTO(entry.getKey(), Math.round(taux * 100.0) / 100.0);
                })
                .collect(Collectors.toList());

        // 3. Trier
        allStats.sort(Comparator.comparingDouble(ModuleStatDTO::getTaux));

        // 4. Extraire Top et Flop SANS DOUBLONS
        // Si on a moins de 5 modules, on les met tous dans une seule liste pour éviter l'effet "miroir"
        Set<ModuleStatDTO> topSet = new LinkedHashSet<>();
        Set<ModuleStatDTO> flopSet = new LinkedHashSet<>();

        // Flop 5 (les plus bas)
        allStats.stream().limit(5).forEach(flopSet::add);

        // Top 5 (les plus hauts)
        Collections.reverse(allStats);
        allStats.stream().limit(5).forEach(topSet::add);

        Map<String, Collection<ModuleStatDTO>> response = new HashMap<>();
        response.put("flop", flopSet);
        response.put("top", topSet);

        return ResponseEntity.ok(response);
    }

    // Classe utilitaire
    private static class AggregatedStat {
        long total; long reussis;
        AggregatedStat(long t, long r) { this.total = t; this.reussis = r; }
    }
}