package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.CategorieQuestion;
import com.example.projetcertitrack.backend.repository.CategorieQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin/categories-questions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CategorieQuestionController {

    private final CategorieQuestionRepository repository;


    @GetMapping("/all")
    public List<CategorieQuestion> getAll() {
        return repository.findAllWithQuestions();
    }


    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestBody CategorieQuestion cat) {
        if(repository.existsByNom(cat.getNom())) {
            return ResponseEntity.badRequest().body("Cette catégorie existe déjà.");
        }
        return ResponseEntity.ok(repository.save(cat));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CategorieQuestion cat) {
        return repository.findById(id)
                .map(existingCat -> {

                    if (repository.existsByNom(cat.getNom()) && !existingCat.getNom().equals(cat.getNom())) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Cette catégorie existe déjà !");
                    }
                    existingCat.setNom(cat.getNom());
                    existingCat.setDescription(cat.getDescription());
                    return ResponseEntity.ok(repository.save(existingCat));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return repository.findById(id).map(cat -> {

            if (cat.getQuestions() != null && !cat.getQuestions().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("tu dois supprimer les questions trouver dans cette categorie d'abord");
            }

            repository.deleteById(id);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}