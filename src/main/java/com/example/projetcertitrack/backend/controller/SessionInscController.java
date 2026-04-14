package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.SessionInscDTO;
import com.example.projetcertitrack.backend.entity.Inscription;
import com.example.projetcertitrack.backend.entity.SessionInscription;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.InscriptionRepository;
import com.example.projetcertitrack.backend.repository.SessionInscriptionRepository;
import com.example.projetcertitrack.backend.service.SessionInscService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions-inscription")
@CrossOrigin(origins = "http://localhost:4200")
public class SessionInscController {

    @Autowired
    private SessionInscService sessionInscService;

    @Autowired
    private SessionInscriptionRepository sessionInscRepo;

    // --- PARTIE ADMIN TENANT ---

    /**
     * Crée une nouvelle session d'inscription pour un module
     */
    // Dans SessionInscController.java

    /*@PostMapping("/admin/creer")
    public ResponseEntity<?> creerSession(@RequestBody SessionInscDTO sessionDto) {
        try {

            SessionInscription nouvelleSession = sessionInscService.saveSessionInsc(sessionDto);
            return ResponseEntity.ok(nouvelleSession);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }

    }*/


    @PostMapping("/admin/creer")
    public ResponseEntity<?> creerSession(@RequestBody SessionInscDTO sessionDto) {
        try {
            // Appelle le service qui contient la validation LocalDate
            SessionInscription nouvelleSession = sessionInscService.saveSessionInsc(sessionDto);
            return ResponseEntity.ok(nouvelleSession);

        } catch (RuntimeException e) {
            // On prépare une réponse JSON propre pour Angular
            Map<String, String> errorResponse = new HashMap<>();

            // Si le message est null, on met un texte par défaut pour éviter le NPE
            String message = (e.getMessage() != null) ? e.getMessage() : "Erreur de validation des dates";

            errorResponse.put("error", message);

            // On renvoie un code 400 (Bad Request)
            return ResponseEntity.badRequest().body(errorResponse);

        } catch (Exception e) {
            // Pour toute autre erreur imprévue (Base de données, etc.)
            e.printStackTrace(); // Utile pour voir le détail dans ta console Java
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Une erreur technique est survenue sur le serveur."));
        }
    }

    /**
     * Liste toutes les sessions d'inscription d'un Tenant
     */
    @GetMapping("/admin/tenant/{tenantId}")
    public List<SessionInscription> getSessionsByTenant(@PathVariable Long tenantId) {
        return sessionInscService.getSessionsByTenant(tenantId);
    }

    /**
     * Supprimer une session
     */
    // Dans SessionInscController.java

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> supprimerSession(@PathVariable Long id) {
        try {
            // Vérifier si la session existe avant de supprimer pour éviter une erreur brute
            if (!sessionInscRepo.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "La session avec l'ID " + id + " n'existe pas."));
            }

            sessionInscRepo.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Session supprimée avec succès !"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la suppression : " + e.getMessage()));
        }
    }

    // --- PARTIE CANDIDAT ---

    /**
     * Liste les sessions ouvertes (actives) pour un module spécifique
     * Utile pour afficher le bouton "S'inscrire" en Angular
     */
    @GetMapping("/candidat/actives/{moduleTenantId}")
    public List<SessionInscription> getSessionsActives(@PathVariable Long moduleTenantId) {
        return sessionInscRepo.findActiveByModuleTenant(moduleTenantId);
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<?> updateSession(@PathVariable Long id, @RequestBody SessionInscDTO sessionDto) {
        try {
            // On peut réutiliser la logique du service ou créer une méthode update dédiée
            SessionInscription miseAJour = sessionInscService.updateSessionInsc(id, sessionDto);
            return ResponseEntity.ok(miseAJour);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
