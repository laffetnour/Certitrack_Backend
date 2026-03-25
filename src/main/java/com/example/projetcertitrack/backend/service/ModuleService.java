package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleService {
    private final ModuleRepository repository;

    public List<Module> getAll() { return repository.findAll(); }

    public List<Module> getByCategorie(Long idCat) {
        return repository.findByCategorieModuleId(idCat);
    }

    public Module save(Module module) { return repository.save(module); }

    public Module update(Long id, Module details) {
        // 1. On cherche l'existant
        Module m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));

        // 2. On ne met à jour QUE les champs modifiables
        m.setNom(details.getNom());
        m.setSeuilScore(details.getSeuilScore());
        m.setDureeQCM(details.getDureeQCM());
        m.setDisponibilite(details.isDisponibilite());

        // 3. Attention à la catégorie : on vérifie qu'elle n'est pas nulle
        if (details.getCategorieModule() != null) {
            m.setCategorieModule(details.getCategorieModule());
        }

        return repository.save(m);
    }

    public void delete(Long id) { repository.deleteById(id); }
}