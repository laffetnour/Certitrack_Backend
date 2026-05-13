package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.ResultatExamenDisplayDTO;
import com.example.projetcertitrack.backend.service.ResultatExamenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resultatsExamen")
@CrossOrigin(origins = "http://localhost:4200")
public class ResultatExamenController {

    @Autowired
    private ResultatExamenService resultatService;

    @GetMapping("/template/{sessionId}")
    public ResponseEntity<byte[]> downloadTemplate(@PathVariable Long sessionId) {
        byte[] excelContent = resultatService.generateTemplate(sessionId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=template_session_" + sessionId + ".xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelContent);
    }

    /*@PostMapping("/import/{sessionId}")
    public ResponseEntity<String> importResultats(
            @RequestParam("file") MultipartFile file,
            @PathVariable Long sessionId) {
        try {
            resultatService.importResultats(file, sessionId);
            return ResponseEntity.ok("Importation réussie et résultats vérifiés.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de l'importation : " + e.getMessage());
        }
    }*/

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
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<List<ResultatExamenDisplayDTO>> getResultatsBySession(@PathVariable Long sessionId) {
        List<ResultatExamenDisplayDTO> resultats = resultatService.getResultatsBySession(sessionId);
        return ResponseEntity.ok(resultats);
    }
}
