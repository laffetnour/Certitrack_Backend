package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SessionTest;
import com.example.projetcertitrack.backend.entity.EtatSession;
import com.example.projetcertitrack.backend.service.SessionTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/session-test")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SessionTestController {

    private final SessionTestService sessionTestService;

    @GetMapping("/module/{moduleTenantId}")
    public ResponseEntity<List<SessionTest>> getSessionsByModuleTenant(@PathVariable Long moduleTenantId) {
        return ResponseEntity.ok(sessionTestService.getSessionsByModuleTenant(moduleTenantId));
    }

    @GetMapping("/etat/{etat}")
    public ResponseEntity<List<SessionTest>> getSessionsByEtat(@PathVariable EtatSession etat) {
        return ResponseEntity.ok(sessionTestService.getSessionsByEtat(etat));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionTest> getSession(@PathVariable Long id) {
        return ResponseEntity.ok(sessionTestService.getSessionById(id));
    }

    /*@PostMapping("/add/{moduleTenantId}")
    public ResponseEntity<SessionTest> addSessionTest(
            @PathVariable Long moduleTenantId,
            @RequestBody SessionTest sessionTest) {
        return ResponseEntity.ok(sessionTestService.addSessionTest(moduleTenantId, sessionTest));
    }*/
    @PostMapping("/add/{moduleTenantId}/{userId}")
    public ResponseEntity<SessionTest> addSessionTest(
            @PathVariable Long moduleTenantId,
            @PathVariable Long userId,
            @RequestBody SessionTest sessionTest) {

        return ResponseEntity.ok(
                sessionTestService.addSessionTest(moduleTenantId, sessionTest, userId)
        );
    }

    /*@PutMapping("/update/{id}")
    public ResponseEntity<SessionTest> updateSession(
            @PathVariable Long id,
            @RequestBody SessionTest sessionTest) {
        return ResponseEntity.ok(sessionTestService.updateSession(id, sessionTest));
    }*/
    @PutMapping("/update/{id}/{userId}")
    public ResponseEntity<SessionTest> updateSession(
            @PathVariable Long id,
            @PathVariable Long userId,
            @RequestBody SessionTest sessionTest) {

        return ResponseEntity.ok(sessionTestService.updateSession(id, sessionTest, userId));
    }

    /*@DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteSession(@PathVariable Long id) {
        sessionTestService.deleteSession(id);
        return ResponseEntity.ok().build();
    }*/

    @DeleteMapping("/delete/{id}/{userId}")
    public ResponseEntity<?> deleteSession(
            @PathVariable Long id,
            @PathVariable Long userId) {

        sessionTestService.deleteSession(id, userId);
        return ResponseEntity.ok().build();
    }
    /*@GetMapping("/all")
    public ResponseEntity<List<SessionTest>> getAllSessions() {
        return ResponseEntity.ok(sessionTestService.getAllSessions());
    }*/
    /*@GetMapping("/my-sessions/{userId}")
    public ResponseEntity<List<SessionTest>> getMySessions(@PathVariable Long userId) {
        return ResponseEntity.ok(sessionTestService.getSessionsByUserTenant(userId));
    }*/

    @GetMapping("/active-with-test/user/{userId}")
    public ResponseEntity<List<ModuleTenant>> getActiveModulesByUser(@PathVariable Long userId) {
        List<ModuleTenant> modules = sessionTestService.getActiveModulesByUserTenant(userId);
        return ResponseEntity.ok(modules);
    }
    @GetMapping("/my-sessions/{userId}")
    public ResponseEntity<List<SessionTest>> getMySessions(@PathVariable Long userId) {
        return ResponseEntity.ok(sessionTestService.getSessionsByUserTenant(userId));
    }
}