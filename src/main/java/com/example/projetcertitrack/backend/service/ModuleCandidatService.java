
package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/*@Service
@RequiredArgsConstructor
public class ModuleCandidatService {

    private final SpecialiteModuleRepository specialiteModuleRepo;
    private final ModuleTenantRepository moduleTenantRepo;
    private final UserRepository userRepository;
    private final InscriptionRepository inscriptionRepo;

    public Map<String, Object> getModulesForCandidat(Long userId, Long specialiteId, Long tenantId) {
        // 1. Récupérer le mode d'affichage via la spécialité
        List<SpecialiteModule> specModules = specialiteModuleRepo.findBySpecialiteId(specialiteId);
        String mode = specModules.isEmpty() ? "fixe" : specModules.get(0).getModeAffichage();

        // 2. Identifier les modules où l'utilisateur a déjà une inscription active (Liste Noire)
        List<Long> idsModulesInscrits = inscriptionRepo.findByCandidat_IdUtilisateur(userId).stream()
                .filter(ins -> ins.getSession().getEtat() != EtatSession.cloturee)
                .map(ins -> ins.getSession().getModuleTenant().getModule().getIdModule())
                .collect(Collectors.toList());

        // Dans ton service Java, à la fin de getModulesForCandidat
        List<Map<String, Object>> detailsInscriptions = inscriptionRepo.findByCandidat_IdUtilisateur(userId).stream()
                .map(ins -> mapModuleWithSessionInfo(ins.getSession().getModuleTenant()))
                .toList();




        // 3. Préparer les modules Affectés (Spécialité) en filtrant les inscrits
        List<Map<String, Object>> modulesAffectes = specModules.stream()
                .map(sm -> mapModuleWithSessionInfo(sm.getModuleTenant()))
                .filter(m -> {
                    var moduleObj = (com.example.projetcertitrack.backend.entity.Module) m.get("module");
                    return !idsModulesInscrits.contains(moduleObj.getIdModule());
                })
                .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("mode", mode);
        result.put("modulesAffectes", modulesAffectes);
        result.put("inscriptionsIds", idsModulesInscrits);
        result.put("inscriptionsDetail", detailsInscriptions);

        // 4. Gérer le mode OUVERT (Autres modules)
        if ("ouverte".equalsIgnoreCase(mode)) {
            List<ModuleTenant> tousActifs = moduleTenantRepo.findActiveByTenantId(tenantId);

            // On exclut les modules déjà présents dans la spécialité
            List<Long> idsModulesSpec = specModules.stream()
                    .map(sm -> sm.getModuleTenant().getModule().getIdModule())
                    .toList();

            List<Map<String, Object>> autresModules = tousActifs.stream()
                    .filter(mt ->
                            !idsModulesSpec.contains(mt.getModule().getIdModule()) &&
                                    !idsModulesInscrits.contains(mt.getModule().getIdModule())
                    )
                    .map(this::mapModuleWithSessionInfo)
                    .toList();

            result.put("modulesOuverts", autresModules);
        }
        return result;
    }

    private Map<String, Object> mapModuleWithSessionInfo(ModuleTenant mt) {
        Map<String, Object> map = new HashMap<>();
        map.put("idModuleTenant", mt.getId()); // ID du module pour info
        map.put("avecTest", mt.isAvecTest());
        map.put("seuilScore", mt.getSeuilScore());
        map.put("module", mt.getModule());

        var sessionActive = (mt.getSessions() == null) ? null : mt.getSessions().stream()
                .filter(s -> s.getEtat() == EtatSession.enCours)
                .findFirst()
                .orElse(null);

        if (sessionActive != null) {
            map.put("id", sessionActive.getId()); // On met l'ID de la SESSION ici !
            map.put("hasActiveSession", true);
        } else {
            map.put("id", null);
            map.put("hasActiveSession", false);
        }
        return map;
    }

    public Map<String, Object> getModulesForConnectedCandidat(String email) {
        Utilisateur user = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return getModulesForCandidat(user.getIdUtilisateur(), user.getSpecialite().getIdSpecialite(), user.getTenant().getIdTenant());
    }
}*/

@Service
@RequiredArgsConstructor
public class ModuleCandidatService {

    private final SpecialiteModuleRepository specialiteModuleRepo;
    private final ModuleTenantRepository moduleTenantRepo;
    private final UserRepository userRepository;
    private final InscriptionRepository inscriptionRepo;
    private final SessionRepository sessionRepo;

    public Map<String, Object> getModulesForCandidat(Long userId, Long specialiteId, Long tenantId) {

        List<SpecialiteModule> specModules = specialiteModuleRepo.findBySpecialiteId(specialiteId);
        String mode = specModules.isEmpty() ? "FIXE" : specModules.get(0).getModeAffichage().toUpperCase();

        List<Long> idsModulesInscrits = inscriptionRepo.findByCandidat_IdUtilisateur(userId).stream()
                .map(ins -> ins.getModuleTenant().getModule().getIdModule())
                .distinct()
                .collect(Collectors.toList());

        List<Map<String, Object>> modulesAffectes = specModules.stream()
                .filter(sm -> !idsModulesInscrits.contains(sm.getModuleTenant().getModule().getIdModule()))
                .map(sm -> mapModuleWithSessionInfo(sm.getModuleTenant(), idsModulesInscrits))
                .toList();

        List<Map<String, Object>> detailsInscriptions = inscriptionRepo.findByCandidat_IdUtilisateur(userId).stream()
                .map(ins -> {
                    ModuleTenant mt = ins.getModuleTenant(); // On utilise le module spécifique
                    Map<String, Object> map = mapModuleWithSessionInfo(mt, idsModulesInscrits);
                    map.put("dateInscription", ins.getDhCreation());
                    map.put("sessionIdValide", ins.getSession().getId());
                    return map;
                })
                .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("mode", mode);
        result.put("modulesAffectes", modulesAffectes);
        result.put("inscriptionsIds", idsModulesInscrits);
        result.put("inscriptionsDetail", detailsInscriptions);


        if ("OUVERTE".equalsIgnoreCase(mode)) {
            List<ModuleTenant> tousActifs = moduleTenantRepo.findActiveByTenantId(tenantId);

            List<Long> idsModulesAffectes = specModules.stream()
                    .map(sm -> sm.getModuleTenant().getModule().getIdModule())
                    .toList();

            List<Map<String, Object>> autresModules = tousActifs.stream()
                    .filter(mt -> !idsModulesAffectes.contains(mt.getModule().getIdModule()))
                    .map(mt -> mapModuleWithSessionInfo(mt, idsModulesInscrits))
                    .toList();

            result.put("modulesOuverts", autresModules);
        }
        return result;
    }



    private Map<String, Object> mapModuleWithSessionInfo(ModuleTenant mt, List<Long> idsModulesInscrits) {
        Map<String, Object> map = new HashMap<>();
        map.put("idModuleTenant", mt.getId());
        map.put("avecTest", mt.isAvecTest());
        map.put("seuilScore", mt.getSeuilScore());
        map.put("module", mt.getModule());

        boolean estInscrit = idsModulesInscrits.contains(mt.getModule().getIdModule());
        map.put("isAlreadySubscribed", estInscrit);

        // 🔥 Correction : On cherche en base au lieu d'utiliser mt.getSessions()
        Session sessionActive = sessionRepo.findActiveSessionByModuleTenantId(mt.getId(), EtatSession.enCours)
                .orElse(null);

        if (sessionActive != null) {
            map.put("sessionIdValide", sessionActive.getId());
            map.put("hasActiveSession", true);
        } else {
            map.put("sessionIdValide", null);
            map.put("hasActiveSession", false);
        }
        return map;
    }

    public Map<String, Object> getModulesForConnectedCandidat(String email) {
        Utilisateur user = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (!(user instanceof Candidat candidat)) {
            throw new RuntimeException("L'utilisateur n'est pas un candidat");
        }


        /*if (user.getSpecialite() == null || user.getTenant() == null) {
            throw new RuntimeException("Profil candidat incomplet (Spécialité ou Tenant manquant)");
        }

        return getModulesForCandidat(user.getIdUtilisateur(),
                user.getSpecialite().getIdSpecialite(),
                user.getTenant().getIdTenant());*/

        if (candidat.getSpecialite() == null || candidat.getTenant() == null) {
            throw new RuntimeException("Profil candidat incomplet (Spécialité ou Tenant manquant)");
        }

        return getModulesForCandidat(
                candidat.getIdUtilisateur(),
                candidat.getSpecialite().getIdSpecialite(),
                candidat.getTenant().getIdTenant()
        );
    }
}