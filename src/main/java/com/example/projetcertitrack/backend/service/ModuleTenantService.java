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

    @Transactional
    public ModuleTenant ajouterModuleAuTenantParUser(Long idUtilisateur, Long moduleId) {
        // 1. Trouver l'utilisateur et son tenant
        Utilisateur user = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Cet utilisateur n'est lié à aucun établissement (Tenant)");
        }

        Long tenantId = user.getTenant().getIdTenant();

        // 2. Vérifier les doublons
        if (moduleTenantRepository.existsByTenantAndModule(tenantId, moduleId)) {
            throw new RuntimeException("Ce module est déjà dans votre catalogue.");
        }

        // 3. Récupérer les proxies
        Tenant tenant = tenantRepository.getReferenceById(tenantId);
        com.example.projetcertitrack.backend.entity.Module module = moduleRepository.getReferenceById(moduleId);

        // 4. Création
        ModuleTenant mt = ModuleTenant.builder()
                .tenant(tenant)
                .module(module)
                .dateAjout(new java.util.Date())
                .estActif(false)
                .build();

        return moduleTenantRepository.save(mt);
    }

    public List<ModuleTenant> getModulesByUserId(Long idUtilisateur) {
        // 1. Trouver l'utilisateur
        Utilisateur user = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // 2. Récupérer son tenant
        Tenant tenant = user.getTenant();
        if (tenant == null) return new ArrayList<>();

        // 3. Retourner les modules de ce tenant
        return moduleTenantRepository.findByTenantId(tenant.getIdTenant());
    }



    /*@Transactional
    public void deleteModuleTenant(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));



        if (hasActiveOrPlannedSession(mt)) {
            throw new RuntimeException(
                    "Suppression impossible : Ce module possède un historique de sessions \" +\n" +
                            " \"(planifiées, en cours ou clôturées). Vous ne pouvez pas le supprimer");
        }

        // 3. NETTOYAGE DES SPÉCIALITÉS (La clé du problème)
        // On le fait en deux étapes pour être sûr que Hibernate et la BDD sont synchronisés
        try {
            // 1. On supprime d'abord les spécialités liées par sécurité
            specialiteModuleRepository.deleteByModuleTenant_Id(id);

            // 2. On force la suppression SQL native
            moduleTenantRepository.forceDeleteModuleTenantById(id);

            // 3. On logue pour confirmer en console
            System.out.println("ModuleTenant " + id + " forcé à la suppression.");

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du forçage de la suppression : " + e.getMessage());
        }
    }*/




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

            // 🚀 AJOUT : On vérifie l'état après l'inversion
            if (!mt.isEstActif()) {
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());
            }
        }

        moduleTenantRepository.saveAll(modules);
    }





    //777777777777777777777777777777777777777777777777777777777777777777777777777777777777777777777777777777777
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

        // 🚀 LOGIQUE DE VÉRIFICATION DU CHANGEMENT D'ÉTAT
        // Si l'utilisateur essaie de changer le mode (avecTest change de valeur)
        if (mt.isAvecTest() != avecTest) {

            // On vérifie s'il existe au moins une session non clôturée
            boolean aUneSessionActive = mt.getSessions().stream()
                    .anyMatch(s -> s.getEtat() == EtatSession.enCours);

            if (aUneSessionActive) {
                throw new RuntimeException("Action impossible : vous avez des sessions en cours ou prévues. " +
                        "Clôturez toutes les sessions avant de changer le mode de test.");
            }
        }

        // Si on arrive ici, c'est que soit le mode n'a pas changé, soit il n'y a pas de sessions actives
        mt.setAvecTest(avecTest);
        mt.setCapacite(capacite); // On met à jour le quota global ici

       /* if (avecTest) {
            mt.setSeuilScore(seuilScore);
        } else {
            // Règle : Si on passe en "Sans Test", on remet le score à null
            mt.setSeuilScore(null);
        }*/
        mt.setSeuilScore(seuilScore);

        return moduleTenantRepository.saveAndFlush(mt);
    }




    @Transactional
    public ModuleTenant toggleModule(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ModuleTenant introuvable"));

        boolean nouveauStatut = !mt.isEstActif();

        // 🚀 CAS désactivation : Vérifier sessions planifiées ou en cours
        if (!nouveauStatut) {
            if (hasActiveOrPlannedSession(mt)) {
                // Ce message sera envoyé au Frontend
                throw new RuntimeException("Désactivation impossible : Le module possède des sessions en cours ou planifiées.");
            }
        }

        // 🚀 CAS activation : Vérifier capacité
        if (nouveauStatut) {
            if (mt.getCapacite() == null || mt.getCapacite() <= 0) {
                throw new RuntimeException("Veuillez définir une capacité (quota) avant d'activer ce module.");
            }
        }

        mt.setEstActif(nouveauStatut);

        if (!mt.isEstActif()) {
            specialiteModuleRepository.deleteByModuleTenant_Id(id);
        }

        return moduleTenantRepository.saveAndFlush(mt);
    }


    /*@Transactional
    public Map<String, Object> bulkUpdateStatus(List<Long> ids, boolean status) {

        List<ModuleTenant> modules = moduleTenantRepository.findAllById(ids);

        List<Long> successIds = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (ModuleTenant mt : modules) {

            if (!status) { // ❗ seulement si désactivation

                boolean hasBlockedSession = mt.getSessions().stream()
                        .anyMatch(s -> s.getEtat() == EtatSession.enCours
                                || s.getEtat() == EtatSession.planifiee);

                if (hasBlockedSession) {
                    errors.add("Module '" + mt.getModule().getNom() + "' ignoré (contient des session en cours ou planifiée)");
                    continue;
                }
            }

            // ✅ autorisé
            mt.setEstActif(status);

            if (!status) {
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());
            }

            successIds.add(mt.getId());
        }

        moduleTenantRepository.saveAll(modules);

        // 🔥 retour sans DTO
        Map<String, Object> result = new HashMap<>();
        result.put("successIds", successIds);
        result.put("errors", errors);

        return result;
    }
*/


    @Transactional
    public Map<String, Object> bulkUpdateStatus(List<Long> ids, boolean status) {
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(ids);

        List<ModuleTenant> modulesToUpdate = new ArrayList<>(); // Pour ne sauvegarder que les réussites
        List<Long> successIds = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (ModuleTenant mt : modules) {
            String nomModule = mt.getModule().getNom();

            // 1. Condition de blocage pour la désactivation (status == false)
            if (!status) {
                boolean hasBlockedSession = mt.getSessions().stream()
                        .anyMatch(s -> s.getEtat() == EtatSession.enCours
                                || s.getEtat() == EtatSession.planifiee);

                if (hasBlockedSession) {
                    // On ajoute l'erreur spécifique à ce module
                    errors.add("Module '" + nomModule + "' : ignoré (contient des session en cours ou planifiée)");
                    continue; // On passe IMMÉDIATEMENT au module suivant de la liste
                }
            }

            // 2. Condition de blocage pour l'activation (status == true)
            if (status && (mt.getCapacite() == null || mt.getCapacite() <= 0)) {
                errors.add("Module '" + nomModule + "' : quota non défini.");
                continue;
            }

            // ✅ Si on arrive ici, le module est valide pour la mise à jour
            mt.setEstActif(status);

            if (!status) {
                // Nettoyage des spécialités si on désactive
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());
            }

            modulesToUpdate.add(mt);
            successIds.add(mt.getId());
        }

        // On ne sauvegarde QUE les modules qui ont passé les tests
        if (!modulesToUpdate.isEmpty()) {
            moduleTenantRepository.saveAll(modulesToUpdate);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successIds", successIds);
        result.put("errors", errors); // Contient maintenant tous les messages accumulés
        return result;
    }


    //Parties QUOTAS
    public List<ModuleTenant> getActiveModulesByUserId(Long idUtilisateur) {
        Utilisateur user = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Tenant tenant = user.getTenant();
        if (tenant == null) return new ArrayList<>();

        return moduleTenantRepository.findActiveByTenantId(tenant.getIdTenant());
    }

    @Transactional
    public ModuleTenant updateCapacite(Long id, Integer capacite) {

        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ModuleTenant introuvable"));

        mt.setCapacite(capacite);

        return moduleTenantRepository.saveAndFlush(mt);
    }


    /*@Transactional
    public Map<String, Object> bulkDelete(List<Long> ids) {
        // On utilise findAllById pour récupérer les objets complets avec leurs relations
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(ids);

        List<Long> successIds = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (ModuleTenant mt : modules) {
            // 1. On vérifie la règle métier : Pas de sessions "actives" (en cours ou planifiées)
            if (hasActiveOrPlannedSession(mt)) {
                errors.add("Module '" + mt.getModule().getNom()
                        + "' non supprimé (contient des session en cours ou planifiée)");
                continue;
            }

            try {
                // 2. NETTOYAGE MANUEL DES LIENS (Important pour éviter les erreurs de contraintes)
                // On supprime les spécialités liées à ce ModuleTenant
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());

                // Si vous avez des sessions CLOTURÉES, il faut aussi les supprimer si vous voulez
                // supprimer le module, sinon la clé étrangère bloquera le DELETE du ModuleTenant.
                // repositorySession.deleteByModuleTenantId(mt.getId());

                // 3. SUPPRESSION FINALE
                moduleTenantRepository.forceDeleteModuleTenantById(mt.getId());
                successIds.add(mt.getId());
            } catch (Exception e) {
                errors.add("Erreur technique sur '" + mt.getModule().getNom() + "' : " + e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successIds", successIds);
        result.put("errors", errors);
        return result;
    }*/
    private boolean hasActiveOrPlannedSession(ModuleTenant mt) {
        if (mt.getSessions() == null) return false;

        return mt.getSessions().stream()
                .anyMatch(s ->
                        s.getEtat() == EtatSession.enCours ||
                                s.getEtat() == EtatSession.planifiee
                );
    }



    // 1. Modifiez la méthode de vérification pour inclure TOUTES les sessions
    private boolean hasAnySession(ModuleTenant mt) {
        // Si la liste existe et n'est pas vide, on bloque (clôturées incluses)
        return mt.getSessions() != null && !mt.getSessions().isEmpty();
    }

    // 2. Mise à jour de la suppression unitaire
    @Transactional
    public void deleteModuleTenant(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        // Règle stricte : Blocage si historique présent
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

    // 3. Mise à jour de la suppression groupée (bulkDelete)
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