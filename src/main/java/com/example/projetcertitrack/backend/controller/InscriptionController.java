package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.EtatSession;
import com.example.projetcertitrack.backend.repository.SessionRepository;
import com.example.projetcertitrack.backend.service.InscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/candidat/modules/inscriptions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class InscriptionController {

    private final InscriptionService inscriptionService;
    private final SessionRepository sessionRepository;

    @PostMapping
    public ResponseEntity<?> inscrireCandidat(@RequestBody Map<String, Long> payload, Principal principal) {
        try {
            String email = principal.getName();

            // Extraction des deux IDs depuis le corps de la requête
            Long sessionId = payload.get("sessionId");
            Long moduleTenantId = payload.get("moduleTenantId");

            if (sessionId == null || moduleTenantId == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Données manquantes (sessionId ou moduleTenantId)."
                ));
            }

            // Appel au service avec les deux paramètres
            inscriptionService.inscrireCandidat(email, sessionId, moduleTenantId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Inscription au module réussie. Vérifiez vos emails."
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Une erreur technique est survenue."
            ));
        }
    }

    @GetMapping("/count/{idCandidat}")
    public ResponseEntity<Long> getCount(@PathVariable Long idCandidat) {
        long count = inscriptionService.compterInscriptionsCandidat(idCandidat);
        return ResponseEntity.ok(count);
    }


    //affichage scores gmetrix aux candidats
    @GetMapping("/candidat/{id}/inscriptions-gmetrix")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return ResponseEntity.ok(inscriptionService.getInscriptionsAvecDecision(id));
    }


    @GetMapping("/sessions-en-cours")
    public ResponseEntity<Long> getSessionsEnCours() {
        long count = sessionRepository.countByEtat(EtatSession.enCours);
        return ResponseEntity.ok(count);
    }
}
