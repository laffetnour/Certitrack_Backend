package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.categorieModule;
import com.example.projetcertitrack.backend.service.CategorieModuleService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin/categories")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasAuthority('superAdmin')") // Seul le superAdmin peut gérer les catégories
public class CategorieModuleController {

    private final CategorieModuleService service;

    @GetMapping
    public ResponseEntity<List<categorieModule>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<categorieModule> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    /*public ResponseEntity<categorieModule> create(@RequestBody categorieModule categorie) {
        return ResponseEntity.ok(service.save(categorie));
    }*/

    public ResponseEntity<?> create(@RequestBody categorieModule categorie) {
        try {
            categorieModule saved = service.save(categorie);
            return ResponseEntity.ok(saved);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    /*@PutMapping("/{id}")
    public ResponseEntity<categorieModule> update(@PathVariable Long id, @RequestBody categorieModule categorie) {
        return ResponseEntity.ok(service.update(id, categorie));
    }*/
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody categorieModule categorie) {
        try {
            categorieModule updated = service.update(id, categorie);
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            service.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}