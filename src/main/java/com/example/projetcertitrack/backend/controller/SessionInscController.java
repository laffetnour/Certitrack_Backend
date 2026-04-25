package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.SessionInscDTO;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Session;
import com.example.projetcertitrack.backend.service.SessionInscService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/session")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SessionInscController {

    private final SessionInscService service;

    @GetMapping("/modules/{userId}")
    public List<ModuleTenant> getModules(@PathVariable Long userId) {
        return service.getModules(userId);
    }

    @GetMapping("/my/{userId}")
    public List<Session> getMy(@PathVariable Long userId) {
        return service.getMySessions(userId);
    }

    @GetMapping("/module/{id}")
    public List<Session> getByModule(@PathVariable Long id) {
        return service.getByModule(id);
    }

    /*@PostMapping("/add/{moduleId}/{userId}")
    public Session add(@PathVariable Long moduleId,
                       @PathVariable Long userId,
                       @RequestBody Session s) {
        return service.addSession(moduleId, s, userId);
    }*/

    @PostMapping("/add/{userId}")
    public Session add(@RequestParam List<Long> moduleIds, // Liste passée en paramètres ou dans un DTO
                       @PathVariable Long userId,
                       @RequestBody Session s) {
        return service.addSession(moduleIds, s, userId);
    }

    @PutMapping("/update/{id}/{userId}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @PathVariable Long userId,
                                    @RequestBody SessionInscDTO dto) { // 🔥 Utilise le DTO ici
        try {
            // On passe le DTO au service au lieu de l'entité Session
            Session updatedSession = service.updateSession(id, dto, userId);
            return ResponseEntity.ok(updatedSession);
        } catch (RuntimeException e) {
            // Erreur métier (ex: session non trouvée, conflit de date)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            // Erreur technique imprévue
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}/{userId}")
    public void delete(@PathVariable Long id,
                       @PathVariable Long userId) {
        service.deleteSession(id, userId);
    }
}