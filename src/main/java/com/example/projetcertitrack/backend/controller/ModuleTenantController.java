package com.example.projetcertitrack.backend.controller;


import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.service.ModuleTenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenant-modules")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200") // Pour Angular
public class ModuleTenantController {

    private final ModuleTenantService moduleTenantService;

    @PostMapping("/add")
    public ResponseEntity<ModuleTenant> addModule(
            @RequestParam Long moduleId,
            @RequestParam Long idUtilisateur) { // On reçoit l'ID de l'utilisateur

        ModuleTenant created = moduleTenantService.ajouterModuleAuTenantParUser(idUtilisateur, moduleId);
        return ResponseEntity.ok(created);
    }

    /**
     * Récupérer tous les modules spécifiques à un tenant.
     */
    @GetMapping("/my-modules/{userId}")

    public ResponseEntity<List<ModuleTenant>> getModulesByTenant(@PathVariable Long userId) {
        List<ModuleTenant> modules = moduleTenantService.getModulesByUserId(userId);
        return ResponseEntity.ok(modules);
    }

    /**
     * Supprimer un module du catalogue du tenant.
     */
    @DeleteMapping("/{id}") // L'ID doit correspondre au @PathVariable
    public ResponseEntity<?> deleteModuleTenant(@PathVariable("id") Long id) {
        try {
            moduleTenantService.deleteModuleTenant(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }


    @PutMapping("/{id}/toggle")
    public ResponseEntity<ModuleTenant> toggleModule(@PathVariable Long id) {
        ModuleTenant mt = moduleTenantService.toggleModule(id);
        return ResponseEntity.ok(mt);
    }

    @PutMapping("/{id}/config-test")
    public ResponseEntity<ModuleTenant> configTest(
            @PathVariable Long id,
            @RequestParam boolean avecTest,
            @RequestParam(required = false) Integer seuilScore,
            @RequestParam Integer capacite
    ) {
        ModuleTenant mt = moduleTenantService.configTest(id, avecTest, seuilScore,capacite);
        return ResponseEntity.ok(mt);
    }

    @PutMapping("/bulk-toggle")
    public ResponseEntity<?> bulkToggle(@RequestBody List<Long> ids) {
        moduleTenantService.bulkToggle(ids);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/bulk-status")
    public ResponseEntity<?> bulkStatus(@RequestBody List<Long> ids, @RequestParam boolean active) {
        moduleTenantService.bulkUpdateStatus(ids, active);
        return ResponseEntity.ok().build();
    }

    //PartiesQUOTAS

    @GetMapping("/active/{userId}")
    public ResponseEntity<List<ModuleTenant>> getActiveModules(@PathVariable Long userId) {
        return ResponseEntity.ok(moduleTenantService.getActiveModulesByUserId(userId));
    }

    @PutMapping("/{id}/capacite")
    public ResponseEntity<ModuleTenant> updateCapacite(
            @PathVariable Long id,
            @RequestParam Integer capacite
    ) {
        return ResponseEntity.ok(moduleTenantService.updateCapacite(id, capacite));
    }
}
