package com.example.projetcertitrack.backend.controller;



import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import com.example.projetcertitrack.backend.service.SessionExamenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions-examen")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SessionExamenController {

    private final SessionExamenService sessionExamenService;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody SessionExamen sessionExamen) {
        try {
            SessionExamen created = sessionExamenService.createSession(sessionExamen);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody SessionExamen sessionExamen) {
        try {
            SessionExamen updated = sessionExamenService.updateSession(id, sessionExamen);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            sessionExamenService.deleteSession(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<SessionExamen>> getAll() {
        List<SessionExamen> sessions = sessionExamenService.getAllSessions();
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionExamen> getById(@PathVariable Long id) {
        return sessionExamenService.getById(id)
                .map(session -> ResponseEntity.ok(session))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/modules-last-import")
    public ResponseEntity<List<ModuleTenant>> getModulesLastImport() {
        List<ModuleTenant> modules = sessionExamenService.getModulesLastImport();

        if (modules.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(modules);
    }
}
