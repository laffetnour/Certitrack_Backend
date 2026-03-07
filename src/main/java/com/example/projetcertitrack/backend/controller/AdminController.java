package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.CreateUserRequest;
import com.example.projetcertitrack.backend.dto.UpdateUserRequest;
import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.User;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Obtenir le nom d'établissement de l'admin connecté
    private String getNomEtablissement() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User admin = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        // Vérifier si l'établissement existe
        if (admin.getNomEtablissement() == null || admin.getNomEtablissement().isEmpty()) {
            throw new RuntimeException("Établissement non défini pour cet admin");
        }

        return admin.getNomEtablissement();
    }

    // GET - Liste des candidats du même établissement
    /*@GetMapping("/candidats")
    public ResponseEntity<List<UserReponse>> getCandidats() {
        try {
            String nomEtab = getNomEtablissement();
            List<User> candidats = userRepository.findByRoleAndNomEtablissement("CANDIDAT", nomEtab);

            List<UserReponse> dtos = candidats.stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            // En cas d'erreur, retourner tous les candidats (pour le débogage)
            List<User> candidats = userRepository.findByRole("CANDIDAT");
            List<UserReponse> dtos = candidats.stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        }
    }*/

    @GetMapping("/candidats")
    public ResponseEntity<List<UserReponse>> getCandidats() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User admin = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        String nomEtab = admin.getNomEtablissement();

        // Utiliser Role.CANDIDAT au lieu de "CANDIDAT"
        List<User> candidats = userRepository.findByRoleAndNomEtablissement(Role.CANDIDAT, nomEtab);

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
        String nomEtab = getNomEtablissement();

        User user = User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .nomEtablissement(nomEtab)
                .role(Role.CANDIDAT)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        return ResponseEntity.ok(mapToDTO(savedUser));
    }

    // PUT - Modifier un candidat
    @PutMapping("/candidats/{id}")
    public ResponseEntity<UserReponse> updateCandidat(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setNom(request.getNom());
                    user.setPrenom(request.getPrenom());
                    user.setUsername(request.getUsername());
                    //user.setNomEtablissement(request.getNomEtablissement());

                    User updatedUser = userRepository.save(user);
                    return ResponseEntity.ok(mapToDTO(updatedUser));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT - Activer/Désactiver un candidat
    @PutMapping("/candidats/{id}/status")
    public ResponseEntity<UserReponse> toggleStatus(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setEnabled(!user.isEnabled());
                    User updatedUser = userRepository.save(user);
                    return ResponseEntity.ok(mapToDTO(updatedUser));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT - Activer plusieurs candidats
    @PutMapping("/candidats/activate-multiple")
    public ResponseEntity<String> activateMultiple(@RequestBody List<Long> ids) {
        List<User> users = userRepository.findAllById(ids);
        users.forEach(user -> user.setEnabled(true));
        userRepository.saveAll(users);
        return ResponseEntity.ok(users.size() + " candidats activés");
    }

    // PUT - Désactiver plusieurs candidats
    @PutMapping("/candidats/deactivate-multiple")
    public ResponseEntity<String> deactivateMultiple(@RequestBody List<Long> ids) {
        List<User> users = userRepository.findAllById(ids);
        users.forEach(user -> user.setEnabled(false));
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
    private UserReponse mapToDTO(User user) {
        return UserReponse.builder()
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .username(user.getUsername())
                .nomEtablissement(user.getNomEtablissement())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .build();
    }
}