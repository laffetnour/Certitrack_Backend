package com.example.projetcertitrack.backend.service;


import com.example.projetcertitrack.backend.entity.categorieModule;
import com.example.projetcertitrack.backend.repository.CategorieModuleRepository;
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

    public categorieModule save(categorieModule categorie) {
        return repository.save(categorie);
    }

    public categorieModule update(Long id, categorieModule details) {
        categorieModule cat = getById(id);
        cat.setNom(details.getNom());
        cat.setDescription(details.getDescription());
        return repository.save(cat);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}