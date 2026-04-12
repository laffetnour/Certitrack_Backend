package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Specialite;
import com.example.projetcertitrack.backend.entity.SpecialiteModule;
import com.example.projetcertitrack.backend.repository.ModuleTenantRepository;
import com.example.projetcertitrack.backend.repository.SpecialiteModuleRepository;
import com.example.projetcertitrack.backend.repository.SpecialiteRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecialiteModuleService {

    private final SpecialiteModuleRepository repository;
    private final SpecialiteRepository specialiteRepo;
    private final ModuleTenantRepository moduleTenantRepo;


    public List<SpecialiteModule> getModulesByEtab(Long idEtab) {
        return repository.findByEtablissementId(idEtab);
    }

    @Transactional
    public void affecterModules(List<Long> specIds, List<Long> modIds, String mode, String adminName) {
        for (Long specId : specIds) {
            Specialite spec = specialiteRepo.findById(specId)
                    .orElseThrow(() -> new RuntimeException("Spécialité introuvable"));

            for (Long modId : modIds) {
                // Éviter de créer un doublon si le module est déjà lié
                if (!repository.existsBySpecAndModule(specId, modId)) {
                    ModuleTenant mt = moduleTenantRepo.findById(modId)
                            .orElseThrow(() -> new RuntimeException("Module introuvable"));

                    SpecialiteModule association = new SpecialiteModule();
                    association.setSpecialite(spec);
                    association.setModuleTenant(mt);
                    association.setModeAffichage(mode);
                    association.setAjoutePar(adminName);

                    repository.save(association);
                }
            }
        }
    }
    public List<SpecialiteModule> getModulesBySpec(Long specialiteId) {

        List<SpecialiteModule> associations = repository.findBySpecialiteId(specialiteId);
        if (associations.isEmpty()) {
            System.out.println("Aucun module associé à la spécialité ID : " + specialiteId);
        }

        return associations;
    }

    public void changerModeSpecialite(Long specId, String nouveauMode) {
        repository.updateModeBySpecialiteId(specId, nouveauMode);
    }

    // Supprimer une affectation (Retirer un module)
    public void retirerModuleDeSpecialite(Long idLiaison) {
        repository.deleteById(idLiaison);
    }



}
