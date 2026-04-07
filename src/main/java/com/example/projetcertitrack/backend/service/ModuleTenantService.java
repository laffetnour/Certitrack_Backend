package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import com.example.projetcertitrack.backend.repository.ModuleTenantRepository;
import com.example.projetcertitrack.backend.repository.TenantRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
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

    @Transactional
    public void deleteModuleTenant(Long id) {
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
    }
}