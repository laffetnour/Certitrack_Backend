package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.TestInfosDTO;
import com.example.projetcertitrack.backend.entity.Epreuve;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Session;
import com.example.projetcertitrack.backend.repository.SessionRepository;
import com.example.projetcertitrack.backend.service.EpreuveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/*@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TestController {

    private final SessionRepository sessionRepository;


    private final EpreuveService epreuveService;

    @PostMapping("/start/{sessionId}")
    public ResponseEntity<?> startTest(@PathVariable Long sessionId,
                                       Principal principal) {

        if (principal == null) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        Epreuve epreuve =
                epreuveService.genererEpreuve(sessionId, principal.getName());

        return ResponseEntity.ok(epreuve);
    }


    @PostMapping("/submit/{epreuveId}")
    public ResponseEntity<?> submitTest(@PathVariable Long epreuveId, @RequestBody List<Long> reponseIds,@RequestParam int dureeSecondes) {
        // Appelle la méthode de calcul avec la logique stricte QCM et Bonus/Malus
        Epreuve resultat = epreuveService.validerEtCalculerScore(epreuveId, reponseIds, dureeSecondes);

        return ResponseEntity.ok(Map.of(
                "scoreFinal", resultat.getScore(),
                "message", "Test soumis avec succès"
        ));
    }
}*/

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TestController {

    private final EpreuveService epreuveService;
    private final SessionRepository sessionRepository;

    // 🔥 URL mise à jour pour inclure le module spécifique
    @PostMapping("/start/{sessionId}/{moduleTenantId}")
    public ResponseEntity<?> startTest(@PathVariable Long sessionId,
                                       @PathVariable Long moduleTenantId,
                                       Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401).body("Utilisateur non authentifié");
        }

        // Appel du service corrigé avec les deux IDs
        Epreuve epreuve = epreuveService.genererEpreuve(sessionId, moduleTenantId, principal.getName());

        return ResponseEntity.ok(epreuve);
    }

    @PostMapping("/submit/{epreuveId}")
    public ResponseEntity<?> submitTest(
            @PathVariable Long epreuveId,
            @RequestBody List<Long> reponseIds,
            @RequestParam int dureeSecondes) {

        Epreuve resultat = epreuveService.validerEtCalculerScore(epreuveId, reponseIds, dureeSecondes);

        return ResponseEntity.ok(Map.of(
                "scoreFinal", resultat.getScore(),
                "status", resultat.getStatus(), // Ajouté pour info au front
                "message", "Test soumis avec succès"
        ));
    }

    // Dans TestController.java
    @GetMapping("/session/{sessionId}/module/{moduleTenantId}")
    public ResponseEntity<TestInfosDTO> getTestInfos(
            @PathVariable Long sessionId,
            @PathVariable Long moduleTenantId) {

        return sessionRepository.findById(sessionId)
                .map(session -> {
                    String nom = session.getModulesTenants().stream()
                            .filter(m -> m.getId().equals(moduleTenantId))
                            .map(m -> m.getModule().getNom())
                            .findFirst()
                            .orElse("Module inconnu");

                    return ResponseEntity.ok(new TestInfosDTO(
                            nom,
                            session.getDureeMax(),
                            session.getNbreQuestionTechnique()
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}