package com.example.projetcertitrack.backend.controller;



import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import com.example.projetcertitrack.backend.service.DirecteurService;
import com.example.projetcertitrack.backend.service.SessionExamenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.example.projetcertitrack.backend.entity.Module;

@RestController
@RequestMapping("/api/sessions-examen")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SessionExamenController {

    private final SessionExamenService sessionExamenService;
    private final EtablissementRepository etablissementRepository;
    private final DirecteurService directeurService;
    private final UserRepository userRepository;
    private final ModuleRepository moduleRepo;

    /*@PostMapping
    public ResponseEntity<?> create(@RequestBody SessionExamen sessionExamen) {
        try {
            SessionExamen created = sessionExamenService.createSession(sessionExamen);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }*/

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody SessionExamen sessionExamen) {
        try {
            SessionExamen updated = sessionExamenService.updateSession(id, sessionExamen);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            sessionExamenService.deleteSession(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /*@GetMapping
    public ResponseEntity<List<SessionExamen>> getAll() {
        List<SessionExamen> sessions = sessionExamenService.getAllSessions();
        return ResponseEntity.ok(sessions);
    }*/

    /*@GetMapping("/{id}")
    public ResponseEntity<SessionExamen> getById(@PathVariable Long id) {
        return sessionExamenService.getById(id)
                .map(session -> ResponseEntity.ok(session))
                .orElse(ResponseEntity.notFound().build());
    }*/

    /*@GetMapping("/modules-last-import")
    public ResponseEntity<List<ModuleTenant>> getModulesLastImport() {
        List<ModuleTenant> modules = sessionExamenService.getModulesLastImport();

        if (modules.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(modules);
    }*/

    /*@GetMapping("/modules-last-import")
    public ResponseEntity<List<ModuleTenant>> getModulesLastImport(@RequestParam(required = false) Long etabId) {
        try {
            // On réutilise votre méthode resolveEtabId pour la sécurité
            Long idToUse = resolveEtabId(etabId);

            List<ModuleTenant> modules = sessionExamenService.getModulesLastImport(idToUse);

            if (modules.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }*/


    @PostMapping
    public ResponseEntity<?> create(@RequestBody SessionExamen sessionExamen,
                                    @RequestParam(required = false) Long etabId) {
        try {
            Long idToUse = resolveEtabId(etabId); // Votre méthode de filtrage admin
            SessionExamen created = sessionExamenService.createSession(sessionExamen, idToUse);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<SessionExamen>> getAll(@RequestParam(required = false) Long etabId) {
        Long idToUse = resolveEtabId(etabId);
        // On passe une liste d'un seul ID pour réutiliser la méthode du repo
        List<SessionExamen> sessions = sessionExamenService.getSessionsByEtablissements(List.of(idToUse));
        return ResponseEntity.ok(sessions);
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

    private Utilisateur getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));
    }

    @GetMapping("/modules-disponibles")
    public ResponseEntity<List<Module>> getModulesDisponibles() {
        List<Module> modules = moduleRepo.findByDisponibiliteTrue();
        return ResponseEntity.ok(modules);
    }
}
