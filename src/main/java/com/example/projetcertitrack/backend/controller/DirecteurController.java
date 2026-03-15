package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.service.DirecteurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/directeur")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DirecteurController {

    private final DirecteurService directeurService;

    @GetMapping("/administrateurs")
    public ResponseEntity<List<UserReponse>> getAdmins() {
        return ResponseEntity.ok(directeurService.getAdmins());
    }

    @GetMapping("/administrateurs/{id}")
    public ResponseEntity<UserReponse> getAdminById(@PathVariable Long id) {
        return ResponseEntity.ok(directeurService.getAdminById(id));
    }

    /*@PostMapping("/administrateurs")
    public ResponseEntity<UserReponse> createAdmin(@RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(directeurService.createAdmin(request));
    }*/


    @PostMapping("/administrateurs")
    public ResponseEntity<?> createAdmin(@RequestBody CreateUserRequest request) {
        try {
            return ResponseEntity.ok(directeurService.createAdmin(request));
        } catch (RuntimeException e) {

            if (e.getMessage().equals("UTILISATEUR_EXISTE")) {
                return ResponseEntity.badRequest().body("Utilisateur existe déjà");
            }

            return ResponseEntity.internalServerError().body("Erreur serveur");
        }
    }


    @PutMapping("/administrateurs/{id}")
    public ResponseEntity<UserReponse> updateAdmin(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(directeurService.updateAdmin(id, request));
    }

    @PutMapping("/administrateurs/{id}/status")
    public ResponseEntity<UserReponse> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(directeurService.toggleStatus(id));
    }

    @DeleteMapping("/administrateurs/{id}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long id) {
        directeurService.deleteAdmin(id);
        return ResponseEntity.ok().build();
    }



    //selection multiple



    @PutMapping("/administrateurs/activate-multiple")
    public ResponseEntity<Void> activateMultiple(@RequestBody List<Long> ids) {
        ids.forEach(directeurService::activateAdmin);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/administrateurs/deactivate-multiple")
    public ResponseEntity<Void> deactivateMultiple(@RequestBody List<Long> ids) {
        ids.forEach(directeurService::deactivateAdmin);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/administrateurs/delete-multiple")
    public ResponseEntity<Void> deleteMultiple(@RequestBody List<Long> ids) {
        ids.forEach(directeurService::deleteAdmin);
        return ResponseEntity.ok().build();
    }
}