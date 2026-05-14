/*package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.service.ModuleCandidatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/candidat/modules")
@RequiredArgsConstructor
public class ModuleCandidatController {

    private final ModuleCandidatService service;

    @GetMapping

    public ResponseEntity<?> getModules(java.security.Principal principal) {
        // On passe l'email de l'utilisateur au service
        return ResponseEntity.ok(
                service.getModulesForConnectedCandidat(principal.getName())
        );
    }
}*/


package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.StatCandidatDTO;
import com.example.projetcertitrack.backend.entity.ResultatExamen;
import com.example.projetcertitrack.backend.repository.ResultatExamenRepository;
import com.example.projetcertitrack.backend.service.ModuleCandidatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/candidat/modules")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ModuleCandidatController {

    private final ModuleCandidatService service;
    private final ResultatExamenRepository resultatRepo;

    @GetMapping
    public ResponseEntity<?> getModules(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body("Utilisateur non authentifié");
        }

        return ResponseEntity.ok(
                service.getModulesForConnectedCandidat(principal.getName())
        );
    }


    @GetMapping("/stats")
    public ResponseEntity<?> getStats(Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401)
                    .body("Utilisateur non authentifié");
        }

        List<ResultatExamen> resultats =
                resultatRepo.findByReservation_Candidat_EmailProfessionnel(
                        principal.getName()
                );

        long total = resultats.size();

        long passed = resultats.stream()
                .filter(r -> r.getResultat() != null
                        && r.getResultat().equalsIgnoreCase("PASS"))
                .count();

        long failed = resultats.stream()
                .filter(r -> r.getResultat() != null
                        && r.getResultat().equalsIgnoreCase("FAIL"))
                .count();

        StatCandidatDTO stats =
                new StatCandidatDTO(total, passed, failed);

        return ResponseEntity.ok(stats);
    }
}
