package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.ImportResponse;
//import com.example.projetcertitrack.backend.entity.CategorieQuestion;
import com.example.projetcertitrack.backend.entity.MotCle;
import com.example.projetcertitrack.backend.repository.MotCleRepository;
import com.example.projetcertitrack.backend.service.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.projetcertitrack.backend.entity.Module;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin/modules")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasAuthority('superAdmin')")
public class ModuleController {
    private final ModuleService service;
    private final MotCleRepository motCleRepository;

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


    /*@PostMapping("/import")
    public ResponseEntity<ImportResponse> importCSV(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(new ImportResponse(0, 0, List.of()));
        }
        try {

            ImportResponse response = service.importModulesCSV(file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {

            return ResponseEntity.internalServerError().build();
        }
    }*/
    @PostMapping("/import")
    public ResponseEntity<ImportResponse> importExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return ResponseEntity.badRequest().build();
        try {
            return ResponseEntity.ok(service.importModulesExcel(file));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }


    @GetMapping("/mot-cles")
    public List<MotCle> getAllMotCles() {
        return motCleRepository.findAll();
    }


}


