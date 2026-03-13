package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/etablissements")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EtablissementController {

    private final EtablissementRepository repository;

    @GetMapping
    public List<Etablissement> getAll() {
        return repository.findAll();
    }
}