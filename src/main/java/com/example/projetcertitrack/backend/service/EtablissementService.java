package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EtablissementService {

    private final EtablissementRepository repository;

    // ✅ GET
    public List<Etablissement> getAll(Tenant tenant) {
        return repository.findByTenant_IdTenant(tenant.getIdTenant());
    }

    // ✅ CREATE
    /*public Etablissement create(Etablissement etab, Tenant tenant) {
        etab.setIdEtab(null);
        etab.setTenant(tenant);
        etab.setStatut(true);
        return repository.save(etab);
    }*/
    public Etablissement create(Etablissement etab, Tenant tenant) {
        etab.setIdEtab(null);
        etab.setTenant(tenant);
        etab.setStatut(true);
        // ✅ saveAndFlush force l'écriture immédiate en DB
        return repository.saveAndFlush(etab);
    }

    // ✅ UPDATE
    /*public Etablissement update(Long id, Etablissement data, Tenant tenant) {
        return repository.findById(id).map(etab -> {
            if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
                throw new RuntimeException("Accès refusé");
            }
            etab.setNom(data.getNom());
            // On ne change pas le statut ici sauf si c'est voulu
            return repository.saveAndFlush(etab);
        }).orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));
    }*/

    public Etablissement update(Long id, Etablissement data, Tenant tenant) {
        Etablissement etab = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        etab.setNom(data.getNom());
        // ✅ On force la mise à jour
        return repository.saveAndFlush(etab);
    }

    // ✅ DELETE
    public void delete(Long id, Tenant tenant) {
        Etablissement etab = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        repository.delete(etab);
    }

    // ✅ TOGGLE
    /*public Etablissement toggleStatus(Long id, Tenant tenant) {
        Etablissement etab = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        // Sécurité : Vérifier que l'établissement appartient bien au tenant
        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        // Inversion propre
        etab.setStatut(!etab.isStatut());

        // On sauvegarde et on force l'écriture immédiate
        return repository.saveAndFlush(etab);
    }*/

    public Etablissement toggleStatus(Long id, Tenant tenant) {
        Etablissement etab = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        etab.setStatut(!etab.isStatut());
        return repository.saveAndFlush(etab);
    }
}