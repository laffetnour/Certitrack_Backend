package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.ResultatExamenDisplayDTO;
import com.example.projetcertitrack.backend.entity.Candidat;
import com.example.projetcertitrack.backend.repository.CandidatRepository;
import com.example.projetcertitrack.backend.service.ResultatExamenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/resultatsExamen")
@CrossOrigin(origins = "http://localhost:4200")
public class ResultatExamenController {

    @Autowired
    private ResultatExamenService resultatService;
    @Autowired
    private CandidatRepository candidatRepository;

    @GetMapping("/template/{sessionId}")
    public ResponseEntity<byte[]> downloadTemplate(@PathVariable Long sessionId) {
        byte[] excelContent = resultatService.generateTemplate(sessionId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=template_session_" + sessionId + ".xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelContent);
    }


    @PostMapping("/import/{sessionId}")
    public ResponseEntity<?> importResultats(@RequestParam("file") MultipartFile file, @PathVariable Long sessionId) {
        try {
            List<String> errors = resultatService.importResultats(file, sessionId);
            return ResponseEntity.ok(errors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur technique : " + e.getMessage());
        }
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<ResultatExamenDisplayDTO>> getResultatsBySession(@PathVariable Long sessionId) {
        List<ResultatExamenDisplayDTO> resultats = resultatService.getResultatsBySession(sessionId);
        return ResponseEntity.ok(resultats);
    }

    /*@GetMapping("/mes-resultats")
    public ResponseEntity<List<ResultatExamenDisplayDTO>> getMyResults(Principal principal) {
        Candidat candidat = candidatRepository.findByEmailProfessionnel(principal.getName())
                .orElseThrow(() -> new RuntimeException("Candidat non trouvé"));

        return ResponseEntity.ok(resultatService.getMyResults(candidat.getIdUtilisateur()));
    }*/

    @GetMapping("/mes-resultats/{candidatId}")
    public ResponseEntity<List<ResultatExamenDisplayDTO>> getAllResults(@PathVariable Long candidatId) {
        return ResponseEntity.ok(resultatService.getAllCandidatResults(candidatId));
    }

}
