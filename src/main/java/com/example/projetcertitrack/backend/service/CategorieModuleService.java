package com.example.projetcertitrack.backend.service;


import com.example.projetcertitrack.backend.entity.categorieModule;
import com.example.projetcertitrack.backend.repository.CategorieModuleRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategorieModuleService {

    private final CategorieModuleRepository repository;

    public List<categorieModule> getAll() {
        return repository.findAll();
    }

    public categorieModule getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'id : " + id));
    }

    /*public categorieModule save(categorieModule categorie) {
        return repository.save(categorie);
    }*/

    public categorieModule save(categorieModule categorie) {
        if (repository.existsByNom(categorie.getNom())) {
            throw new IllegalStateException("Cette catégorie existe déjà !");
        }
        return repository.save(categorie);
    }

    public categorieModule update(Long id, categorieModule details) {
        categorieModule cat = getById(id);

        boolean exists = repository.existsByNom(details.getNom());
        if (exists && !cat.getNom().equals(details.getNom())) {
            throw new IllegalStateException("Cette catégorie existe déjà !");
        }
        cat.setNom(details.getNom());
        cat.setDescription(details.getDescription());
        return repository.save(cat);
    }

    public void delete(Long id) {
        categorieModule category = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Catégorie non trouvée"));

        if (category.getModules() != null && !category.getModules().isEmpty()) {

            throw new IllegalStateException("Cette catégorie contient encore des modules. Supprimez-les d'abord.");
        }

        repository.deleteById(id);
    }
}