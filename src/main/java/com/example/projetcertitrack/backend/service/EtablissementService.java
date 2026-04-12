package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EtablissementService {

    private final EtablissementRepository repository;



    public List<Etablissement> getAll(Tenant tenant) {
        return repository.findByTenant_IdTenant(tenant.getIdTenant());
    }


    public Etablissement create(Etablissement etab, Tenant tenant) {
        etab.setIdEtab(null);
        etab.setTenant(tenant);
        etab.setStatut(true);

        return repository.saveAndFlush(etab);
    }


    public Etablissement update(Long id, Etablissement data, Tenant tenant) {
        Etablissement etab = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        etab.setNom(data.getNom());
        etab.setAdresse(data.getAdresse());
        etab.setImage(data.getImage());

        return repository.saveAndFlush(etab);
    }


    public void delete(Long id, Tenant tenant) {
        Etablissement etab = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        repository.delete(etab);
    }


    @Transactional
    public Etablissement toggleStatus(Long id, Tenant tenant) {
        Etablissement etab = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé : Cet établissement ne vous appartient pas");
        }

        etab.setStatut(!etab.isStatut());


        return repository.save(etab);
    }

    @Transactional
    public void activateMultiple(List<Long> ids, Tenant tenant) {
        List<Etablissement> list = repository.findAllById(ids);
        for (Etablissement e : list) {
            if (e.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
                e.setStatut(true);
            }
        }
        repository.saveAll(list);
    }

    @Transactional
    public void deactivateMultiple(List<Long> ids, Tenant tenant) {
        List<Etablissement> list = repository.findAllById(ids);
        for (Etablissement e : list) {
            if (e.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
                e.setStatut(false);

            }
        }
        repository.saveAll(list);
    }
}