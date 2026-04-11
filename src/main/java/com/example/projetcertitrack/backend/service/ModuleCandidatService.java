package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SpecialiteModule;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.ModuleTenantRepository;
import com.example.projetcertitrack.backend.repository.SpecialiteModuleRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ModuleCandidatService {

    private final SpecialiteModuleRepository specialiteModuleRepo;
    private final ModuleTenantRepository moduleTenantRepo;
    // Importe ton UserRepository au début du fichier
    private final UserRepository userRepository;

    public Map<String, Object> getModulesForCandidat(Long specialiteId, Long tenantId) {

        // 🔹 1. Modules affectés à la spécialité
        List<SpecialiteModule> specialiteModules =
                specialiteModuleRepo.findBySpecialiteId(specialiteId);

        List<ModuleTenant> modulesAffectes = specialiteModules.stream()
                .map(SpecialiteModule::getModuleTenant)
                .toList();

        // 🔹 2. Mode affichage (fixe / ouvert)
        String mode = specialiteModules.isEmpty()
                ? "fixe"
                : specialiteModules.get(0).getModeAffichage();

        Map<String, Object> result = new HashMap<>();
        result.put("mode", mode);
        result.put("modulesAffectes", modulesAffectes);

        // 🔥 3. Si mode ouvert → récupérer autres modules actifs
        // 🔥 Modifie la condition ici
        if (mode != null && mode.toLowerCase().startsWith("ouvert")) {
            List<ModuleTenant> tousActifs = moduleTenantRepo.findActiveByTenantId(tenantId);
            // ... reste du code identique


            // ❗ éviter duplication
            List<Long> idsAffectes = modulesAffectes.stream()
                    .map(ModuleTenant::getId)
                    .toList();

            List<ModuleTenant> autresModules = tousActifs.stream()
                    .filter(mt -> !idsAffectes.contains(mt.getId()))
                    .toList();

            result.put("modulesOuverts", autresModules);
        }

        return result;
    }



    public Map<String, Object> getModulesForConnectedCandidat(String email) {
        // 1. Trouver l'utilisateur par son email
        Utilisateur user = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // 2. Récupérer les IDs directement depuis l'entité Utilisateur
        Long specId = user.getSpecialite().getIdSpecialite();
        Long tenantId = user.getTenant().getIdTenant();

        // 3. Appeler ta logique existante
        return getModulesForCandidat(specId, tenantId);
    }
}