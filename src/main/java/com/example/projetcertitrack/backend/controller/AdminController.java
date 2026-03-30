package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.CreateUserRequest;
import com.example.projetcertitrack.backend.dto.UpdateUserRequest;
import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Specialite;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.SpecialiteRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SpecialiteRepository specialiteRepository;

    // Obtenir le nom d'établissement de l'admin connecté
    private Etablissement getEtablissementAdmin() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur admin = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (admin.getEtablissements() == null || admin.getEtablissements().isEmpty()) {
            throw new RuntimeException("Aucun établissement associé à cet admin");
        }

        return admin.getEtablissements().get(0);
    }


    @GetMapping("/candidats")
    public ResponseEntity<List<UserReponse>> getCandidats() {
        /*Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        Utilisateur admin = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        String nomEtab = admin.getNomEtablissement();*/



        Etablissement etab = getEtablissementAdmin();

        List<Utilisateur> candidats = userRepository
                .findByRoleAndEtablissements_IdEtab(Role.Candidat, etab.getIdEtab());

        List<UserReponse> dtos = candidats.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    // GET - Un candidat par ID
    @GetMapping("/candidats/{id}")
    public ResponseEntity<UserReponse> getCandidatById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(this::mapToDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }



    // POST - Ajouter un candidat
    @PostMapping("/candidats")
    public ResponseEntity<UserReponse> createCandidat(@RequestBody CreateUserRequest request) {
        Etablissement etab = getEtablissementAdmin();

        //ajouter---
        Specialite specialite = specialiteRepository
                .findById(request.getSpecialiteId())
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée"));



        Utilisateur user = Utilisateur.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .emailProfessionnel(request.getUsername())
                .motDePasse(passwordEncoder.encode(request.getPassword()))
                //.nomEtablissement(nomEtab)
                .dateNais(request.getDateNais())
                .role(Role.Candidat)
                .statut(true)
                .specialite(specialite)
                .etablissements(List.of(etab))
                .tenant(etab.getTenant())
                .build();

        Utilisateur savedUser = userRepository.save(user);
        return ResponseEntity.ok(mapToDTO(savedUser));
    }

    // PUT - Modifier un candidat
    /*@PutMapping("/candidats/{id}")
    public ResponseEntity<UserReponse> updateCandidat(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setNom(request.getNom());
                    user.setPrenom(request.getPrenom());
                    user.setEmailProfessionnel(request.getUsername());

                    Utilisateur updatedUser = userRepository.save(user);
                    return ResponseEntity.ok(mapToDTO(updatedUser));
                })
                .orElse(ResponseEntity.notFound().build());
    }*/

    @PutMapping("/candidats/{id}")
    public ResponseEntity<UserReponse> updateCandidat(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setNom(request.getNom());
                    user.setPrenom(request.getPrenom());
                    user.setEmailProfessionnel(request.getUsername()); // Correction
                    user.setDateNais(request.getDateNais()); // Si vous l'ajoutez au DTO Update
                    if (request.getSpecialiteId() != null) {
                        Specialite spec = specialiteRepository.findById(request.getSpecialiteId())
                                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée"));
                        user.setSpecialite(spec);
                    }
                    Utilisateur updatedUser = userRepository.save(user);
                    return ResponseEntity.ok(mapToDTO(updatedUser));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT - Activer/Désactiver un candidat
    @PutMapping("/candidats/{id}/status")
    public ResponseEntity<UserReponse> toggleStatus(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setStatut(!user.isStatut());
                    Utilisateur updatedUser = userRepository.save(user);
                    return ResponseEntity.ok(mapToDTO(updatedUser));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT - Activer plusieurs candidats
    @PutMapping("/candidats/activate-multiple")
    public ResponseEntity<String> activateMultiple(@RequestBody List<Long> ids) {
        List<Utilisateur> users = userRepository.findAllById(ids);
        users.forEach(user -> user.setStatut(true));
        userRepository.saveAll(users);
        return ResponseEntity.ok(users.size() + " candidats activés");
    }

    // PUT - Désactiver plusieurs candidats
    @PutMapping("/candidats/deactivate-multiple")
    public ResponseEntity<String> deactivateMultiple(@RequestBody List<Long> ids) {
        List<Utilisateur> users = userRepository.findAllById(ids);
        users.forEach(user -> user.setStatut(false));
        userRepository.saveAll(users);
        return ResponseEntity.ok(users.size() + " candidats désactivés");
    }

    // DELETE - Supprimer un candidat
    @DeleteMapping("/candidats/{id}")
    public ResponseEntity<Void> deleteCandidat(@PathVariable Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Mapper
    /*private UserReponse mapToDTO(Utilisateur user) {
        return UserReponse.builder()
                .id(user.getIdUtilisateur())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .username(user.getEmailProfessionnel())
                //.nomEtablissement(user.getNomEtablissement())
                .role(user.getRole())
                .enabled(user.isStatut())
                .build();
    }*/


    private UserReponse mapToDTO(Utilisateur user) {
        // Récupérer le nom du premier établissement s'il existe
        String nomEtab = (user.getEtablissements() != null && !user.getEtablissements().isEmpty())
                ? user.getEtablissements().get(0).getNom()
                : "Aucun";

        return UserReponse.builder()
                .id(user.getIdUtilisateur()) // Correction ID
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .username(user.getEmailProfessionnel()) // emailProfessionnel
                .nomEtablissement(nomEtab)
                .role(user.getRole())
                .statut(user.isStatut()) // Correction du nom de champ
                .dateNais(user.getDateNais()) // Ajout de la date
                .specialite(user.getSpecialite())
                .build();
    }

    //ajouter-----

    @GetMapping("/candidats/by-specialite")
    public ResponseEntity<?> getCandidatsBySpecialite() {
        Etablissement etab = getEtablissementAdmin();

        // Récupère toutes les spécialités de l'établissement
        List<Specialite> specialites = etab.getSpecialites();

        // Map pour stocker {specialite -> liste de candidats}
        Map<String, List<UserReponse>> result = new HashMap<>();

        for (Specialite sp : specialites) {
            List<Utilisateur> candidats = userRepository
                    .findByRoleAndSpecialite_IdSpecialiteAndEtablissements_IdEtab(
                            Role.Candidat,
                            sp.getIdSpecialite(),
                            etab.getIdEtab()
                    );
            List<UserReponse> dtos = candidats.stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());

            result.put(sp.getNom(), dtos);
        }

        return ResponseEntity.ok(result);
    }

    //ajouter------

    @GetMapping("/specialites")
    public ResponseEntity<List<Specialite>> getSpecialites() {
        Etablissement etab = getEtablissementAdmin();
        List<Specialite> specialites = etab.getSpecialites();
        return ResponseEntity.ok(specialites);
    }
    @GetMapping("/candidats/count/{idEtab}")
    public ResponseEntity<Long> getCandidatCount(@PathVariable Long idEtab) {
        long count = userRepository.findByRoleAndEtablissements_IdEtab(Role.Candidat, idEtab).size();
        return ResponseEntity.ok(count);
    }

    // Optionnel : Si tu veux aussi la liste complète pour cet établissement
    @GetMapping("/candidats/etablissement/{idEtab}")
    public ResponseEntity<List<Utilisateur>> getCandidatsByEtab(@PathVariable Long idEtab) {
        List<Utilisateur> candidats = userRepository.findByRoleAndEtablissements_IdEtab(Role.Candidat, idEtab);
        return ResponseEntity.ok(candidats);
    }

}