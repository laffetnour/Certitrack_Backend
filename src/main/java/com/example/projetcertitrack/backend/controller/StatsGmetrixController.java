package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.service.InscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidat/stats-gmetrix")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class StatsGmetrixController
{

    private final InscriptionService inscriptionService;

    @GetMapping("/{idCandidat}")
    public ResponseEntity<?> getStats(@PathVariable Long idCandidat)
    {
        return ResponseEntity.ok(inscriptionService.getStatsCirculaire(idCandidat));
    }
}