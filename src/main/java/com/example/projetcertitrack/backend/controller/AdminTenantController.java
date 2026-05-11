package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.CreateUserRequest;
import com.example.projetcertitrack.backend.dto.EtablissementDto;
import com.example.projetcertitrack.backend.dto.UpdateUserRequest;
import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.TenantRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import com.example.projetcertitrack.backend.service.AdminTenantService;
import com.example.projetcertitrack.backend.service.EtablissementService;
import com.example.projetcertitrack.backend.service.InscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin-tenant")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")

public class AdminTenantController {

    private final AdminTenantService service;
    private final UserRepository userRepository;
    private final EtablissementRepository etablissementRepository;
    private final EtablissementService etablissementService;
    private final InscriptionService inscriptionService;
    private final TenantRepository tenantRepository;


    /*private Tenant getTenantAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur admin = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        return admin.getTenant();
    }*/

    // Remplace ton ancienne méthode par celle-ci
    private Tenant getTargetTenant(Long tenantIdFromRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur user = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Si l'utilisateur est SUPERADMIN et qu'un tenantId est fourni, on charge ce tenant
        if (user.getRole() == Role.superAdmin && tenantIdFromRequest != null) {
            // Supposons que tu as accès à un tenantRepository
            return tenantRepository.findById(tenantIdFromRequest)
                    .orElseThrow(() -> new RuntimeException("Tenant spécifié introuvable"));
        }

        // Sinon, on retourne le tenant de l'admin connecté (comportement actuel)
        return user.getTenant();
    }


    private UserReponse mapToDTO(Utilisateur user) {

        /*List<EtablissementDto> etabs = user.getEtablissements()
                .stream()
                .map(e -> EtablissementDto.builder()
                        .id(e.getIdEtab())
                        .nom(e.getNom())
                        .build())
                .toList();

        String nomEtab = !etabs.isEmpty() ? etabs.get(0).getNom() : "Aucun";*/

        EtablissementDto etabDto = null;

        if (user.getEtablissement() != null) {
            etabDto = EtablissementDto.builder()
                    .id(user.getEtablissement().getIdEtab())
                    .nom(user.getEtablissement().getNom())
                    .build();
        }


        return UserReponse.builder()
                .id(user.getIdUtilisateur())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .username(user.getEmailProfessionnel())
                /*.nomEtablissement(nomEtab)
                .etablissements(etabs)*/
                .nomEtablissement(
                        user.getEtablissement() != null
                                ? user.getEtablissement().getNom()
                                : "Aucun"
                )

                .etablissement(etabDto)
                .role(user.getRole())
                .statut(user.isStatut())
                .dateNais(user.getDateNais())
                .idTenant(user.getTenant() != null ? user.getTenant().getIdTenant() : null)
                .build();
    }


    @GetMapping("/directeurs")
    public ResponseEntity<List<UserReponse>> getDirecteurs(@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);

        return ResponseEntity.ok(
                service.getDirecteurs(tenant)
                        .stream()
                        .map(this::mapToDTO)
                        .toList()
        );
    }


    @PostMapping("/directeurs")
    public ResponseEntity<UserReponse> create(@RequestBody CreateUserRequest request,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        return ResponseEntity.ok(mapToDTO(service.createDirecteur(request, tenant)));
    }


    @PutMapping("/directeurs/{id}")
    public ResponseEntity<UserReponse> update(@PathVariable Long id,
                                              @RequestBody UpdateUserRequest request,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        return ResponseEntity.ok(mapToDTO(service.updateDirecteur(id, request, tenant)));
    }


    @PutMapping("/directeurs/{id}/status")
    public ResponseEntity<UserReponse> toggle(@PathVariable Long id,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        return ResponseEntity.ok(mapToDTO(service.toggleStatus(id, tenant)));
    }


    @DeleteMapping("/directeurs/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        service.deleteDirecteur(id, tenant);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/etablissements")
    public ResponseEntity<List<Etablissement>> getEtablissements(@RequestParam(required = false) Long tenantId) {

        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);

        List<Etablissement> list = etablissementRepository
                .findByTenant_IdTenant(tenant.getIdTenant());

        return ResponseEntity.ok(list);
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats(@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        System.out.println("ID Tenant détecté : " + tenant.getIdTenant()); // Vérifiez dans votre console Java

        long nbEtab = etablissementRepository.countByTenant_IdTenant(tenant.getIdTenant());
        long nbDirecteurs = userRepository.countByRoleAndTenant_IdTenant(
                Role.directeurEtab,
                tenant.getIdTenant()
        );



        return ResponseEntity.ok(java.util.Map.of(
                "etablissements", nbEtab,
                "directeurs", nbDirecteurs
        ));
    }

    @PostMapping("/directeurs/delete-multiple")
    public ResponseEntity<Void> deleteMultiple(@RequestBody List<Long> ids,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        service.deleteMultiple(ids, tenant);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/directeurs/activate")
    public ResponseEntity<Void> activateMultiple(@RequestBody List<Long> ids,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        service.activateMultiple(ids, tenant);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/directeurs/deactivate")
    public ResponseEntity<Void> deactivateMultiple(@RequestBody List<Long> ids,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        service.deactivateMultiple(ids, tenant);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/etablissements")
    public ResponseEntity<Etablissement> createEtablissement(@RequestBody Etablissement etab,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        return ResponseEntity.ok(etablissementService.create(etab, tenant));
    }

    @PutMapping("/etablissements/{id}")
    public ResponseEntity<Etablissement> updateEtablissement(
            @PathVariable Long id,
            @RequestBody Etablissement etab,
            @RequestParam(required = false) Long tenantId
    ) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        return ResponseEntity.ok(etablissementService.update(id, etab, tenant));
    }


    @DeleteMapping("/etablissements/{id}")
    public ResponseEntity<Void> deleteEtablissement(@PathVariable Long id,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        etablissementService.delete(id, tenant);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/etablissements/{id}/status")
    public ResponseEntity<Etablissement> toggleEtablissement(@PathVariable Long id,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        return ResponseEntity.ok(etablissementService.toggleStatus(id, tenant));
    }

    @PostMapping("/etablissements/activate")
    public ResponseEntity<Void> activateMultipleEtab(@RequestBody List<Long> ids,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        etablissementService.activateMultiple(ids, tenant);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/etablissements/deactivate")
    public ResponseEntity<Void> deactivateMultipleEtab(@RequestBody List<Long> ids,@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        etablissementService.deactivateMultiple(ids, tenant);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/stats/modules-least")
    public ResponseEntity<?> getLeastUsedModules(@RequestParam(required = false) Long tenantId) {
        //Tenant tenant = getTenantAdmin();
        Tenant tenant = getTargetTenant(tenantId);
        return ResponseEntity.ok(
                inscriptionService.get5LeastUsedModules(tenant.getIdTenant())
        );
    }
}
