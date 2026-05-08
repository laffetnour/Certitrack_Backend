package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Specialite;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import com.example.projetcertitrack.backend.service.DirecteurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/directeur")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")

public class DirecteurController {

    private final DirecteurService directeurService;
    private final EtablissementRepository etablissementRepository;
    private final UserRepository userRepository;

    private Utilisateur getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));
    }
    private Long resolveEtabId(Long paramEtabId) {
        Utilisateur currentUser = getCurrentAuthenticatedUser();
        boolean isAdminTenant = currentUser.getRole().equals(Role.adminTenant);
        boolean isDirecteur = currentUser.getRole().equals(Role.directeurEtab);
        boolean isSuperAdmin = currentUser.getRole().equals(Role.superAdmin);

        if (paramEtabId != null) {
            if (isSuperAdmin) {

                return paramEtabId;
            }
            if (isAdminTenant) {
                boolean belongsToTenant = etablissementRepository.existsByIdEtabAndTenant_IdTenant(
                        paramEtabId,
                        currentUser.getTenant().getIdTenant()
                );

                if (!belongsToTenant) {
                    throw new AccessDeniedException("Sécurité : Cet établissement ne fait pas partie de votre organisation.");
                }
                return paramEtabId;
            }

            if (isDirecteur) {

                return directeurService.getCurrentEtablissement().getIdEtab();
            }
        }

        return directeurService.getCurrentEtablissement().getIdEtab();
    }

    @GetMapping("/administrateurs")
    public ResponseEntity<List<UserReponse>> getAdmins(@RequestParam(required = false) Long etabId) {
        Long idToUse = resolveEtabId(etabId);
        //return ResponseEntity.ok(directeurService.getAdmins());
        return ResponseEntity.ok(directeurService.getAdminsByEtab(idToUse));
    }

    @GetMapping("/administrateurs/{id}")
    public ResponseEntity<UserReponse> getAdminById(@PathVariable Long id) {
        return ResponseEntity.ok(directeurService.getAdminById(id));
    }

    @PostMapping("/administrateurs")
    public ResponseEntity<?> createAdmin(@RequestBody CreateUserRequest request , @RequestParam(required = false) Long etabId) {


        try {
            Long idToUse = resolveEtabId(etabId);
            UserReponse createdAdmin = directeurService.createAdmin(request, idToUse);

            //UserReponse createdAdmin = directeurService.createAdmin(request);
            return ResponseEntity.ok(createdAdmin);

        } catch (RuntimeException e) {



            if ("UTILISATEUR_EXISTE".equals(e.getMessage())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Cet email est déjà utilisé par un autre compte."));
            }


            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Erreur lors de la création : " + e.getMessage()));
        }
    }


    @PutMapping("/administrateurs/{id}")
    public ResponseEntity<UserReponse> updateAdmin(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(directeurService.updateAdmin(id, request));
    }

    @PutMapping("/administrateurs/{id}/status")
    public ResponseEntity<UserReponse> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(directeurService.toggleStatus(id));
    }

    @DeleteMapping("/administrateurs/{id}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long id) {
        directeurService.deleteAdmin(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/administrateurs/activate-multiple")
    public ResponseEntity<Void> activateMultiple(@RequestBody List<Long> ids) {
        ids.forEach(directeurService::activateAdmin);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/administrateurs/deactivate-multiple")
    public ResponseEntity<Void> deactivateMultiple(@RequestBody List<Long> ids) {
        ids.forEach(directeurService::deactivateAdmin);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/administrateurs/delete-multiple")
    public ResponseEntity<Void> deleteMultiple(@RequestBody List<Long> ids) {
        ids.forEach(directeurService::deleteAdmin);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/specialites")
    public ResponseEntity<List<Specialite>> getSpecialites(){
        return ResponseEntity.ok(directeurService.getSpecialites());
    }

    @PostMapping("/specialites")
    public ResponseEntity<Specialite> addSpecialite(@RequestBody Specialite sp, @RequestParam(required = false) Long etabId){
        Long idToUse = resolveEtabId(etabId);
        return ResponseEntity.ok(directeurService.addSpecialite(sp.getNom(), idToUse));
    }

    @PutMapping("/specialites/{id}")
    public ResponseEntity<Specialite> updateSpecialite(
            @PathVariable Long id,
            @RequestBody Specialite sp){
        return ResponseEntity.ok(directeurService.updateSpecialite(id, sp.getNom()));
    }

    @PutMapping("/specialites/{id}/status")
    public ResponseEntity<Specialite> toggleSpecialite(@PathVariable Long id){
        return ResponseEntity.ok(directeurService.toggleSpecialite(id));
    }

    @DeleteMapping("/specialites/{id}")
    public ResponseEntity<Void> deleteSpecialite(@PathVariable Long id, @RequestParam(required = false) Long etabId){
        Long idToUse = resolveEtabId(etabId);
        directeurService.deleteSpecialite(id, idToUse);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats(@RequestParam(required = false) Long etabId) {
        try {
            //Etablissement etab = directeurService.getCurrentEtablissement();
            Etablissement etab = (etabId != null)
                    ? directeurService.getEtablissementById(etabId)
                    : directeurService.getCurrentEtablissement();

            Long idEtab = etab.getIdEtab();
            return ResponseEntity.ok(java.util.Map.of(
                    "etablissement", etab.getNom(),
                    "admins", directeurService.countAdmins(idEtab),
                    "candidats", directeurService.countCandidats(idEtab),
                    "specialites", directeurService.countSpecialites(idEtab)
            ));
        } catch (Exception e) {
            // En cas d'erreur (ex: établissement non trouvé), on renvoie des stats à zéro
            return ResponseEntity.ok(java.util.Map.of(
                    "etablissement", "Non assigné",
                    "admins", 0, "candidats", 0, "specialites", 0
            ));
        }
    }
    @PutMapping("/specialites/activate-multiple")
    public ResponseEntity<Void> activateMultipleSpecialites(@RequestBody List<Long> ids) {
        ids.forEach(id -> directeurService.activateSpecialite(id));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/specialites/deactivate-multiple")
    public ResponseEntity<Void> deactivateMultipleSpecialites(@RequestBody List<Long> ids) {
        ids.forEach(id -> directeurService.deactivateSpecialite(id));
        return ResponseEntity.ok().build();
    }
}
