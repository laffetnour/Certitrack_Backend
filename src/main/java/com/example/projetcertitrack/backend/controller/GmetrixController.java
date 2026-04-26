package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.ImportGmetrixResult;
import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.ScoreGMetrixRepository;
import com.example.projetcertitrack.backend.repository.SessionRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import com.example.projetcertitrack.backend.service.GmetrixImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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



    // =========================
    // IMPORT EXCEL
    // =========================
    @PostMapping("/import")
    public ResponseEntity<?> importFile(@RequestParam("file") MultipartFile file) {
        try {
            ImportGmetrixResult result = service.importExcel(file);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur globale : " + e.getMessage());
        }
    }


    /*@GetMapping("/scores")
    public ResponseEntity<?> getScores(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) Long candidatId,
            @RequestParam(required = false) String classroom) {

        return ResponseEntity.ok(
                repo.filterDTO(sessionId, candidatId, classroom)
        );
    }*/
    @GetMapping("/scores")
    public ResponseEntity<?> getScores(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) Long candidatId,
            @RequestParam(required = false) String classroom) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Utilisateur admin = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        List<Long> etablissementIds = admin.getEtablissements()
                .stream()
                .map(Etablissement::getIdEtab)
                .toList();

        return ResponseEntity.ok(
                repo.filterDTO(etablissementIds, sessionId, candidatId, classroom)
        );
    }

    // =========================
    // FILTRAGE PAR NOM SESSION (NOUVEAU)
    // =========================

    // 🔥 FILTRE PAR NOM SESSION
    @GetMapping("/scores/by-session-name")
    public ResponseEntity<?> getBySessionName(@RequestParam String sessionName) {
        return ResponseEntity.ok(repo.findBySessionName(sessionName));
    }

    // 🔥 LISTE DES SESSIONS POUR SELECT

    @GetMapping("/sessions")
    public ResponseEntity<?> getSessionsForTenant() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        Utilisateur admin = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        Etablissement etab = admin.getEtablissements().get(0);

        Long tenantId = etab.getTenant().getIdTenant();

        return ResponseEntity.ok(
                sessionRepository.findByTenantId(tenantId)
        );
    }
}