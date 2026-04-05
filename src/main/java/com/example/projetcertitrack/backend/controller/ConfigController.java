package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.Configuration;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.ConfigurationRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ConfigController {

    private final ConfigurationRepository configRepository;
    private final UserRepository userRepository;

    /*@GetMapping("/my-config/{userId}")
    public ResponseEntity<Configuration> getUserConfig(@PathVariable Long userId) {
        // On cherche la config de cet utilisateur spécifique
        Configuration config = configRepository.findByUserIdUtilisateur(userId)
                .orElseGet(() -> {
                    // Si aucune config n'existe pour lui, on en crée une par défaut
                    Configuration nc = new Configuration();
                    nc.setTheme("light");
                    // On pourrait ici copier le logo/nom d'une config "Master"
                    return nc;
                });
        return ResponseEntity.ok(config);
    }*/

    @GetMapping("/my-config/{userId}")
    public ResponseEntity<Configuration> getUserConfig(@PathVariable Long userId) {
        return ResponseEntity.ok(configRepository.findByUserIdUtilisateur(userId)
                .orElseGet(() -> {
                    // 1. On cherche l'utilisateur dans la base par son ID
                    Utilisateur user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + userId));

                    // 2. On initialise une configuration par défaut
                    Configuration newConfig = new Configuration();
                    newConfig.setNomPlateforme("Certitrack");
                    newConfig.setTheme("light");
                    newConfig.setLogoSociete("LOGO-2026_VF.png");
                    newConfig.setUser(user); // On attache l'objet user complet récupéré

                    // 3. On sauvegarde pour que l'ID de config soit généré en BDD
                    return configRepository.save(newConfig);
                }));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Configuration> updateConfig(@PathVariable Long id, @RequestBody Configuration configRecue) {
        return configRepository.findById(id).map(configExistante -> {

            // 1. Mise à jour des champs de la configuration
            configExistante.setNomPlateforme(configRecue.getNomPlateforme());
            configExistante.setTheme(configRecue.getTheme());
            configExistante.setLogoSociete(configRecue.getLogoSociete());

            // 2. Gestion de la relation User (le point critique)
           /* if (configRecue.getUser() != null && configRecue.getUser().getIdUtilisateur() != null) {
                // On charge le vrai utilisateur complet depuis la BDD
                // Cela garantit que nom, prenom, photo, etc. ne deviennent pas NULL
                Utilisateur user = userRepository.findById(configRecue.getUser().getIdUtilisateur())
                        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

                configExistante.setUser(user);
            }*/

            // 3. Sauvegarde de l'entité attachée
            Configuration saved = configRepository.save(configExistante);
            return ResponseEntity.ok(saved);

        }).orElse(ResponseEntity.notFound().build());
    }
}