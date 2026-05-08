package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.ImportGmetrixResult;
import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.EtatSession;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.ScoreGMetrixRepository;
import com.example.projetcertitrack.backend.repository.SessionRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import com.example.projetcertitrack.backend.service.DirecteurService;
import com.example.projetcertitrack.backend.service.GmetrixImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/admin/gmetrix")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class GmetrixController {

    private final GmetrixImportService service;
    private final ScoreGMetrixRepository repo;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final DirecteurService directeurService;
    private final EtablissementRepository etablissementRepository;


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



    /*@PostMapping("/import")
    public ResponseEntity<?> importFile(@RequestParam("file") MultipartFile file) {
        try {
            ImportGmetrixResult result = service.importExcel(file);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur globale : " + e.getMessage());
        }
    }*/

    @PostMapping("/import")
    public ResponseEntity<?> importFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long etabId) { // Ajout du paramètre etabId
        try {
            Long idToUse = resolveEtabId(etabId);

            ImportGmetrixResult result = service.importExcel(file, idToUse);

            return ResponseEntity.ok(result);

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur globale lors de l'import : " + e.getMessage());
        }
    }

    @GetMapping("/scores")
    public ResponseEntity<?> getScores(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) Long candidatId,
            @RequestParam(required = false) String classroom,
            @RequestParam(required = false) Long etabId) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Utilisateur admin = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        Long idToUse = resolveEtabId(etabId);
        List<Long> etablissementIds = Collections.singletonList(idToUse);

        /*List<Long> etablissementIds = admin.getEtablissements()
                .stream()
                .map(Etablissement::getIdEtab)
                .toList();*/

        return ResponseEntity.ok(
                repo.filterDTO(etablissementIds, sessionId, candidatId, classroom)
        );
    }

    @GetMapping("/scores/by-session-name")
    public ResponseEntity<?> getBySessionName(@RequestParam String sessionName,@RequestParam(required = false) Long etabId) {

        Long idToUse = resolveEtabId(etabId);
        Etablissement etab = etablissementRepository.findById(idToUse)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable"));

        return ResponseEntity.ok(repo.findBySessionNameAndEtab(sessionName, idToUse));
    }

    @GetMapping("/sessions")
    public ResponseEntity<?> getSessionsForTenant(@RequestParam(required = false) Long etabId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        /*Utilisateur admin = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));*/

        Long idToUse = resolveEtabId(etabId);
        Etablissement etab = etablissementRepository.findById(idToUse)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable"));

        //Etablissement etab = admin.getEtablissements().get(0);

        Long tenantId = etab.getTenant().getIdTenant();

        /*return ResponseEntity.ok(
                sessionRepository.findByTenantId(tenantId)
        );*/
        return ResponseEntity.ok(
                sessionRepository.findSessionsByTenantAndEtat(
                        tenantId,
                        EtatSession.cloturee
                ));
    }
}