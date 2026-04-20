package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.Epreuve;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Session;
import com.example.projetcertitrack.backend.repository.SessionRepository;
import com.example.projetcertitrack.backend.service.EpreuveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TestController {

    private final SessionRepository sessionRepository;

    @GetMapping("/session/{id}")
    public ResponseEntity<?> getInfosTest(@PathVariable Long id) {

        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        ModuleTenant mt = session.getModuleTenant();

        return ResponseEntity.ok(Map.of(
                "moduleNom", mt.getModule().getNom(),
                "duree", session.getDureeMax()
        ));
    }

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
}
