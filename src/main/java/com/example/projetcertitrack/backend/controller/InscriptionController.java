package com.example.projetcertitrack.backend.controller;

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

    @PostMapping("/session/{sessionId}")
    public ResponseEntity<?> inscrireCandidat(@PathVariable Long sessionId, Principal principal) {
        try {
            String email = principal.getName();

            inscriptionService.inscrireCandidat(email, sessionId);
            System.out.println("ID reçu par le backend : " + sessionId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Votre inscription a été enregistrée avec succès. Vérifiez vos emails."
            ));

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (Exception e) {

            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Une erreur technique est survenue lors de l'inscription."
            ));
        }
    }

    @GetMapping("/count/{idCandidat}")
    public ResponseEntity<Long> getCount(@PathVariable Long idCandidat) {
        long count = inscriptionService.compterInscriptionsCandidat(idCandidat);
        return ResponseEntity.ok(count);
    }

}
