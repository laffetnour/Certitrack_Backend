package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ModuleTenantService {

    private final ModuleTenantRepository moduleTenantRepository;
    private final TenantRepository tenantRepository;
    private final ModuleRepository moduleRepository;

    private final SpecialiteModuleRepository specialiteModuleRepository;
    private final UserRepository utilisateurRepository;
    private final NotificationService notificationService;

    private Tenant resolveTenant(Long id) {
        Optional<Utilisateur> user = utilisateurRepository.findById(id);
        if (user.isPresent() && user.get().getTenant() != null) {
            return user.get().getTenant();
        }
        return tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Impossible de trouver un établissement avec l'ID : " + id));
    }

    @Transactional
    public ModuleTenant ajouterModuleAuTenantParUser(Long targetId, Long moduleId) {
        Tenant tenant = resolveTenant(targetId);
        Long tenantId = tenant.getIdTenant();

        if (moduleTenantRepository.existsByTenantAndModule(tenantId, moduleId)) {
            throw new RuntimeException("Ce module est déjà dans votre catalogue.");
        }

        com.example.projetcertitrack.backend.entity.Module module = moduleRepository.getReferenceById(moduleId);

        ModuleTenant mt = ModuleTenant.builder()
                .tenant(tenant)
                .module(module)
                .dateAjout(new java.util.Date())
                .estActif(false)
                .build();

        ModuleTenant savedMt = moduleTenantRepository.save(mt);

        return savedMt;
    }

    /*@Transactional
    public ModuleTenant ajouterModuleAuTenantParUser(Long idUtilisateur, Long moduleId) {
        Utilisateur user = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Cet utilisateur n'est lié à aucun établissement (Tenant)");
        }


        Long tenantId = user.getTenant().getIdTenant();

        if (moduleTenantRepository.existsByTenantAndModule(tenantId, moduleId)) {
            throw new RuntimeException("Ce module est déjà dans votre catalogue.");
        }

        // 3. Récupérer les proxies
         Tenant tenant = tenantRepository.getReferenceById(tenantId);
        com.example.projetcertitrack.backend.entity.Module module = moduleRepository.getReferenceById(moduleId);

        ModuleTenant mt = ModuleTenant.builder()
                .tenant(tenant)
                .module(module)
                .dateAjout(new java.util.Date())
                .estActif(false)
                .build();

        ModuleTenant savedMt = moduleTenantRepository.save(mt);

        return savedMt;
    }*/

    /*public List<ModuleTenant> getModulesByUserId(Long idUtilisateur) {
        Utilisateur user = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Tenant tenant = user.getTenant();
        if (tenant == null) return new ArrayList<>();

        return moduleTenantRepository.findByTenantId(tenant.getIdTenant());
    }*/

    public List<ModuleTenant> getModulesByUserId(Long targetId) {
        try {
            Tenant tenant = resolveTenant(targetId);
            return moduleTenantRepository.findByTenantId(tenant.getIdTenant());
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }



    @Transactional
    public void bulkToggle(List<Long> ids) {
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(ids);

        for (ModuleTenant mt : modules) {
            boolean aUneSessionEnCours = mt.getSessions().stream()
                    .anyMatch(s -> s.getEtat() == EtatSession.enCours);

            if (aUneSessionEnCours) {
                throw new RuntimeException("Action impossible : session en cours sur " + mt.getModule().getNom());
            }
            mt.setEstActif(!mt.isEstActif());

            if (!mt.isEstActif()) {
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());
            }
        }

        moduleTenantRepository.saveAll(modules);
    }


    @Transactional
    public ModuleTenant configTest(Long id, boolean avecTest, Integer seuilScore, Integer capacite) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ModuleTenant introuvable"));

        // 🚀 MODIFICATION ICI : On ne bloque QUE si l'état est "en_cours"
        boolean aUneSessionEnCours = mt.getSessions().stream()
                .anyMatch(s -> s.getEtat() == EtatSession.enCours);

        if (aUneSessionEnCours) {
            throw new RuntimeException("Action impossible : une session est actuellement en cours.");
        }

        if (mt.isAvecTest() != avecTest) {

            boolean aUneSessionActive = mt.getSessions().stream()
                    .anyMatch(s -> s.getEtat() == EtatSession.enCours);

            if (aUneSessionActive) {
                throw new RuntimeException("Action impossible : vous avez des sessions en cours ou prévues. " +
                        "Clôturez toutes les sessions avant de changer le mode de test.");
            }
        }

        mt.setAvecTest(avecTest);
        mt.setCapacite(capacite);


        mt.setSeuilScore(seuilScore);

        return moduleTenantRepository.saveAndFlush(mt);
    }




    @Transactional
    public ModuleTenant toggleModule(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ModuleTenant introuvable"));

        boolean nouveauStatut = !mt.isEstActif();

        if (!nouveauStatut) {
            if (hasActiveOrPlannedSession(mt)) {
                throw new RuntimeException("Désactivation impossible : Le module possède des sessions en cours ou planifiées.");
            }
        }

        if (nouveauStatut) {
            if (mt.getCapacite() == null || mt.getCapacite() <= 0) {
                throw new RuntimeException("Veuillez définir une capacité (quota) avant d'activer ce module.");
            }

            String nomTenant = mt.getTenant().getNom();
            String nomModule = mt.getModule().getNom();
            Long tenantId = mt.getTenant().getIdTenant();

            String titre = "Module activé";
            String message = "Le module '" + nomModule + "' est désormais disponible dans le catalogue de " + nomTenant + ".";

            notificationService.notifyDirecteursByTenant(tenantId, titre, message);
        }

        mt.setEstActif(nouveauStatut);

        if (!mt.isEstActif()) {
            specialiteModuleRepository.deleteByModuleTenant_Id(id);
        }

        return moduleTenantRepository.saveAndFlush(mt);
    }



    @Transactional
    public Map<String, Object> bulkUpdateStatus(List<Long> ids, boolean status) {
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(ids);

        List<ModuleTenant> modulesToUpdate = new ArrayList<>();
        List<Long> successIds = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (ModuleTenant mt : modules) {
            String nomModule = mt.getModule().getNom();

            if (!status) {
                boolean hasBlockedSession = mt.getSessions().stream()
                        .anyMatch(s -> s.getEtat() == EtatSession.enCours
                                || s.getEtat() == EtatSession.planifiee);

                if (hasBlockedSession) {
                    errors.add("Module '" + nomModule + "' : ignoré (contient des session en cours ou planifiée)");
                    continue;
                }
            }

            if (status && (mt.getCapacite() == null || mt.getCapacite() <= 0)) {
                errors.add("Module '" + nomModule + "' : quota non défini.");
                continue;
            }

            mt.setEstActif(status);

            if (!status) {
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());
            }

            modulesToUpdate.add(mt);
            successIds.add(mt.getId());
        }

        if (!modulesToUpdate.isEmpty()) {
            moduleTenantRepository.saveAll(modulesToUpdate);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successIds", successIds);
        result.put("errors", errors);
        return result;
    }

    /*public List<ModuleTenant> getActiveModulesByUserId(Long idUtilisateur) {
        Utilisateur user = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Tenant tenant = user.getTenant();
        if (tenant == null) return new ArrayList<>();

        return moduleTenantRepository.findActiveByTenantId(tenant.getIdTenant());
    }*/

    public List<ModuleTenant> getActiveModulesByUserId(Long targetId) {
        Tenant tenant = resolveTenant(targetId);
        return moduleTenantRepository.findActiveByTenantId(tenant.getIdTenant());
    }

    @Transactional
    public ModuleTenant updateCapacite(Long id, Integer capacite) {

        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ModuleTenant introuvable"));

        mt.setCapacite(capacite);

        return moduleTenantRepository.saveAndFlush(mt);
    }

    private boolean hasActiveOrPlannedSession(ModuleTenant mt) {
        if (mt.getSessions() == null) return false;

        return mt.getSessions().stream()
                .anyMatch(s ->
                        s.getEtat() == EtatSession.enCours ||
                                s.getEtat() == EtatSession.planifiee
                );
    }

    private boolean hasAnySession(ModuleTenant mt) {
        return mt.getSessions() != null && !mt.getSessions().isEmpty();
    }

    @Transactional
    public void deleteModuleTenant(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        if (hasAnySession(mt)) {
            throw new RuntimeException("Suppression impossible : Ce module possède un historique de sessions (clôturées ou autres).");
        }

        try {
            specialiteModuleRepository.deleteByModuleTenant_Id(id);
            moduleTenantRepository.forceDeleteModuleTenantById(id);
        } catch (Exception e) {
            throw new RuntimeException("Erreur technique lors de la suppression.");
        }
    }

    @Transactional
    public Map<String, Object> bulkDelete(List<Long> ids) {
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(ids);
        List<Long> successIds = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (ModuleTenant mt : modules) {
            if (hasAnySession(mt)) {
                errors.add("Module '" + mt.getModule().getNom() + "' conservé car il possède des sessions.");
                continue;
            }

            try {
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());
                moduleTenantRepository.forceDeleteModuleTenantById(mt.getId());
                successIds.add(mt.getId());
            } catch (Exception e) {
                errors.add("Erreur sur '" + mt.getModule().getNom() + "' : " + e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successIds", successIds);
        result.put("errors", errors);
        return result;
    }

}