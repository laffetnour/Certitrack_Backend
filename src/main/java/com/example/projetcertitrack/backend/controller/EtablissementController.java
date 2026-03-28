package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Specialite;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.SpecialiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/etablissements")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EtablissementController {

    private final EtablissementRepository repository;
    private final SpecialiteRepository specialiteRepository;

    @GetMapping
    /*public List<Etablissement> getAll() {
        return repository.findAll();
    }*/
    public List<Etablissement> getAll() {
        return repository.findActiveEtablissementsWithActiveTenant();
    }

    @GetMapping("/{id}/specialites")
    public List<Specialite> getSpecialitesByEtablissement(@PathVariable Long id) {

        return specialiteRepository.findByEtablissements_IdEtab(id);

    }
}