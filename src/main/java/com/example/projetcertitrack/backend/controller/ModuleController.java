package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.service.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.projetcertitrack.backend.entity.Module;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin/modules")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasAuthority('superAdmin')")
public class ModuleController {
    private final ModuleService service;

    @PostMapping
    public ResponseEntity<Module> create(@RequestBody Module module) {
        return ResponseEntity.ok(service.save(module));
    }

    @GetMapping
    public ResponseEntity<List<Module>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/{id}")
    public Module update(@PathVariable Long id, @RequestBody Module module) {

        return service.update(id, module);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Dans ModuleController.java
    @PutMapping("/{id}/toggle-status") // On change Patch en Put
    public ResponseEntity<Module> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(service.toggleStatus(id));
    }

    @PutMapping("/activate")
    public void activateModules(@RequestBody List<Long> ids) {
        service.activateModules(ids);
    }

    @PutMapping("/deactivate")
    public void deactivateModules(@RequestBody List<Long> ids) {
        service.deactivateModules(ids);
    }
}


