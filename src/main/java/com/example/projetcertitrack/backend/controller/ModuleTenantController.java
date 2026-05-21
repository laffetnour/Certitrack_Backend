package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.service.ModuleTenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tenant-modules")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ModuleTenantController
{
    private final ModuleTenantService moduleTenantService;

    @PostMapping("/add")
    public ResponseEntity<ModuleTenant> addModule(
            @RequestParam Long moduleId,
            @RequestParam Long idUtilisateur)
    {
        ModuleTenant created = moduleTenantService.ajouterModuleAuTenantParUser(idUtilisateur, moduleId);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/my-modules/{userId}")
    public ResponseEntity<List<ModuleTenant>> getModulesByTenant(@PathVariable Long userId)
    {
        List<ModuleTenant> modules = moduleTenantService.getModulesByUserId(userId);
        return ResponseEntity.ok(modules);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteModuleTenant(@PathVariable("id") Long id)
    {
        try
        {
            moduleTenantService.deleteModuleTenant(id);
            return ResponseEntity.ok().build();
        }
        catch (Exception e)
        {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<?> toggleModule(@PathVariable Long id)
    {
        try
        {
            ModuleTenant mt = moduleTenantService.toggleModule(id);
            return ResponseEntity.ok(mt);
        }
        catch (RuntimeException e)
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/config-test")
    public ResponseEntity<ModuleTenant> configTest(
            @PathVariable Long id,
            @RequestParam boolean avecTest,
            @RequestParam(required = false) Integer seuilScore,
            @RequestParam Integer capacite
    )
    {
        ModuleTenant mt = moduleTenantService.configTest(id, avecTest, seuilScore,capacite);
        return ResponseEntity.ok(mt);
    }

    @PutMapping("/bulk-toggle")
    public ResponseEntity<?> bulkToggle(@RequestBody List<Long> ids)
    {
        moduleTenantService.bulkToggle(ids);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/bulk-status")
    public ResponseEntity<Map<String, Object>> bulkStatus(
            @RequestBody List<Long> ids,
            @RequestParam boolean active)
    {
        return ResponseEntity.ok(
                moduleTenantService.bulkUpdateStatus(ids, active)
        );
    }

    @PutMapping("/bulk-delete")
    public ResponseEntity<Map<String, Object>> bulkDelete(@RequestBody List<Long> ids)
    {
        return ResponseEntity.ok(
                moduleTenantService.bulkDelete(ids)
        );
    }

    @GetMapping("/active/{userId}")
    public ResponseEntity<List<ModuleTenant>> getActiveModules(@PathVariable Long userId)
    {
        return ResponseEntity.ok(moduleTenantService.getActiveModulesByUserId(userId));
    }

    @PutMapping("/{id}/capacite")
    public ResponseEntity<ModuleTenant> updateCapacite(
            @PathVariable Long id,
            @RequestParam Integer capacite
    )
    {
        return ResponseEntity.ok(moduleTenantService.updateCapacite(id, capacite));
    }
}
