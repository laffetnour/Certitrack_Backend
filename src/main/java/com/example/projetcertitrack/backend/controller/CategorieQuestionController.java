package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.CategorieQuestion;
import com.example.projetcertitrack.backend.repository.CategorieQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin/categories-questions")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CategorieQuestionController {

    private final CategorieQuestionRepository repository;

    // Récupérer toutes les catégories pour le filtre Angular
    @GetMapping("/all")
    public List<CategorieQuestion> getAll() {
        return repository.findAll();
    }

    // Ajouter une catégorie manuellement via l'interface
    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestBody CategorieQuestion cat) {
        if(repository.existsByNom(cat.getNom())) {
            return ResponseEntity.badRequest().body("Cette catégorie existe déjà.");
        }
        return ResponseEntity.ok(repository.save(cat));
    }

    // Supprimer une catégorie
    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}