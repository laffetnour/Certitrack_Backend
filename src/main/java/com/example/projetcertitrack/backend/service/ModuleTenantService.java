package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
                .orElseThrow(() -> new EntityNotFoundException("ID non trouvé"));

        // 🚀 AJOUT ICI : Vérification état "en_cours" uniquement
        boolean aUneSessionEnCours = mt.getSessions().stream()
                .anyMatch(s -> s.getEtat() == EtatSession.enCours);

        if (aUneSessionEnCours) {
            throw new RuntimeException("Suppression impossible : une session est en cours.");
        }


        System.out.println("Tentative de suppression de l'ID : " + id);
        if (moduleTenantRepository.existsById(id)) {
            moduleTenantRepository.forceDeleteById(id);
            System.out.println("Suppression réussie en BDD");
            //moduleTenantRepository.flush();
        } else {
            System.out.println("L'ID " + id + " n'existe pas en BDD !");
            // Forcer une erreur pour que le Frontend tombe dans le bloc 'error'
            throw new EntityNotFoundException("ID non trouvé");
        }
    }*/

    /*@Transactional
    public void deleteModuleTenant(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        // Vérifier "enCours" pour bloquer la suppression
        boolean aUneSessionEnCours = mt.getSessions().stream()
                .anyMatch(s -> s.getEtat() == EtatSession.enCours);

        if (aUneSessionEnCours) {
            throw new RuntimeException("Suppression impossible : une session est actuellement en cours pour ce module.");
        }

        // Si vous utilisez un delete custom (forceDeleteById)
        moduleTenantRepository.forceDeleteById(id);
    }*/

    @Transactional
    public void deleteModuleTenant(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        // 🚀 NOUVELLE RÈGLE : Si la liste des sessions n'est pas vide (peu importe l'état)
        if (mt.getSessions() != null && !mt.getSessions().isEmpty()) {
            throw new RuntimeException(
                    "Suppression impossible : Ce module possède un historique de sessions " +
                            "(planifiées, en cours ou clôturées). Vous ne pouvez pas le supprimer."
            );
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

            // 🚀 AJOUT : On vérifie l'état après l'inversion
            if (!mt.isEstActif()) {
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());
            }
        }

        moduleTenantRepository.saveAll(modules);
    }



   /* @Transactional
    public ModuleTenant configTest(Long id, boolean avecTest, Integer seuilScore) {

        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ModuleTenant introuvable"));

        mt.setAvecTest(avecTest);

        if (avecTest) {
            mt.setSeuilScore(seuilScore);
        } else {
            mt.setSeuilScore(null);
        }

        return moduleTenantRepository.saveAndFlush(mt);
    }*/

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

        if (avecTest) {
            mt.setSeuilScore(seuilScore);
        } else {
            // Règle : Si on passe en "Sans Test", on remet le score à null
            mt.setSeuilScore(null);
        }

        return moduleTenantRepository.saveAndFlush(mt);
    }

    /*@Transactional
    public ModuleTenant toggleModule(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ModuleTenant introuvable"));

        mt.setEstActif(!mt.isEstActif());

        // On force la synchronisation
        return moduleTenantRepository.saveAndFlush(mt);
    }*/

    @Transactional
    public ModuleTenant toggleModule(Long id) {
        ModuleTenant mt = moduleTenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ModuleTenant introuvable"));
        boolean aUneSessionEnCours = mt.getSessions().stream()
                .anyMatch(s -> s.getEtat() == EtatSession.enCours);

        if (aUneSessionEnCours) {
            throw new RuntimeException("Action impossible : une session est en cours.");
        }

        mt.setEstActif(!mt.isEstActif());

        // 🚀 AJOUT : Si on désactive, on nettoie les spécialités
        if (!mt.isEstActif()) {
            specialiteModuleRepository.deleteByModuleTenant_Id(id);
        }

        return moduleTenantRepository.saveAndFlush(mt);
    }

    @Transactional
    public void bulkUpdateStatus(List<Long> ids, boolean status) {
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(ids);
        for (ModuleTenant mt : modules) {
            boolean aUneSessionEnCours = mt.getSessions().stream()
                    .anyMatch(s -> s.getEtat() == EtatSession.enCours);

            if (aUneSessionEnCours) {
                throw new RuntimeException("Action groupée impossible : le module '" +
                        mt.getModule().getNom() + "' a une session en cours.");
            }
            mt.setEstActif(status);

            // 🚀 AJOUT : Si le nouveau statut est désactivé (false)
            if (!status) {
                specialiteModuleRepository.deleteByModuleTenant_Id(mt.getId());
            }
        }
        moduleTenantRepository.saveAll(modules);
        moduleTenantRepository.flush();
    }

    /*@Transactional
    public void bulkUpdateStatus(List<Long> ids, boolean status) {
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(ids);
        for (ModuleTenant mt : modules) {
            mt.setEstActif(status);
        }
        moduleTenantRepository.saveAll(modules);
        moduleTenantRepository.flush();
    }*/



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


}