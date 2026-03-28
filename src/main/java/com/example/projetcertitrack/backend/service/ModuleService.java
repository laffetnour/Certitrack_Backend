package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import jakarta.transaction.Transactional;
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

    /*public Module save(Module module) { return repository.save(module); }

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
    }*/

    public Module save(Module module) {
        return repository.save(module); // OK si frontend envoie motCles
    }

    public Module update(Long id, Module details) {
        Module m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));

        m.setNom(details.getNom());
        m.setSeuilScore(details.getSeuilScore());
        m.setDureeQCM(details.getDureeQCM());
        m.setDisponibilite(details.isDisponibilite());
        m.setCategorieModule(details.getCategorieModule());

        // Gestion propre des mots-clés
        if (details.getMotCles() != null) {
            m.getMotCles().clear();
            m.getMotCles().addAll(details.getMotCles());
        }

        return repository.save(m);
    }


   /* public void delete(Long id) { repository.deleteById(id); }*/

    @Transactional // Important pour que toute l'opération soit atomique
    public void delete(Long id) {
        // 1. On récupère le module avec ses mots-clés
        Module module = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));

        // 2. On supprime le module.
        // Grâce au CascadeType.ALL, Hibernate va :
        // - Supprimer les entrées dans 'module_motcle' (la table de jointure)
        // - Supprimer les entrées correspondantes dans 'mot_cle'
        repository.delete(module);
    }


    // Dans ModuleService.java
    public Module toggleStatus(Long id) {
        Module m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));
        m.setDisponibilite(!m.isDisponibilite()); // Inverse l'état actuel
        return repository.save(m);
    }


    public void activateModules(List<Long> ids) {
        List<Module> modules = repository.findAllById(ids);
        modules.forEach(m -> m.setDisponibilite(true));
        repository.saveAll(modules);
    }

    public void deactivateModules(List<Long> ids) {
        List<Module> modules = repository.findAllById(ids);
        modules.forEach(m -> m.setDisponibilite(false));
        repository.saveAll(modules);
    }
}