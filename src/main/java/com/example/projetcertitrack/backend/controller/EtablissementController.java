package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Specialite;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.SpecialiteRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/etablissements")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EtablissementController {

    private final EtablissementRepository repository;
    private final SpecialiteRepository specialiteRepository;

   /* @GetMapping

    public List<Etablissement> getAll() {
        return repository.findActiveEtablissementsWithActiveTenant();
    }*/


    private final UserRepository userRepository; // Ajoutez ceci

    @GetMapping("/public/all")
    public List<Etablissement> getAllPublic() {
        return repository.findAll();
    }

    @GetMapping
    public List<Etablissement> getAll() {
        // Récupérer l'utilisateur connecté
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Utilisateur user = userRepository.findByEmailProfessionnel(auth.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Retourner uniquement les établissements du tenant de l'utilisateur
        return repository.findActiveByTenant(user.getTenant().getIdTenant());
    }

    @GetMapping("/{id}/specialites")
    public List<Specialite> getSpecialitesByEtablissement(@PathVariable Long id) {

        return specialiteRepository.findByEtablissements_IdEtab(id);

    }
}