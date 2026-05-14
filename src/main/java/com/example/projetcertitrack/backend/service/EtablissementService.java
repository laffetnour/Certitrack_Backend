package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.entity.Utilisateur;

import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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


        return repository.saveAndFlush(etab);
    }


    /*public void delete(Long id, Tenant tenant) {
        Etablissement etab = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        repository.delete(etab);
    }*/

    public void delete(Long id, Tenant tenant) {

        Etablissement etab = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Établissement introuvable"
                        )
                );

        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Accès refusé à cet établissement"
            );
        }

        boolean hasUsers =
                repository.existsByIdEtabAndUtilisateursIsNotEmpty(id);

        boolean hasSessions =
                repository.existsByIdEtabAndSessionsExamensIsNotEmpty(id);

        boolean hasSpecialites =
                repository.existsByIdEtabAndSpecialitesIsNotEmpty(id);

        if (hasUsers || hasSessions || hasSpecialites) {

            StringBuilder message = new StringBuilder(
                    "Impossible de supprimer cet établissement car il contient : "
            );

            if (hasUsers) {
                message.append("des utilisateurs, ");
            }

            if (hasSessions) {
                message.append("des sessions d'examen, ");
            }

            if (hasSpecialites) {
                message.append("des spécialités, ");
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    message.substring(0, message.length() - 2)
            );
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