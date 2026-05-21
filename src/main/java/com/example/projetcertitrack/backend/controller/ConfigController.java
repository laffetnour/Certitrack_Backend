package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.Configuration;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.ConfigurationRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ConfigController {

    private final ConfigurationRepository configRepository;
    private final UserRepository userRepository;

    @GetMapping("/my-config/{userId}")
    public ResponseEntity<Configuration> getUserConfig(@PathVariable Long userId)
    {
        return ResponseEntity.ok(configRepository.findByUserIdUtilisateur(userId)
                .orElseGet(() ->
                {
                    Utilisateur user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + userId));

                    Configuration newConfig = new Configuration();
                    newConfig.setNomPlateforme("Certitrack");
                    newConfig.setTheme("light");
                    newConfig.setLogoSociete("LOGO-2026_VF.png");
                    newConfig.setUser(user);
                    return configRepository.save(newConfig);
                }
                ));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Configuration> updateConfig(@PathVariable Long id, @RequestBody Configuration configRecue)
    {
        return configRepository.findById(id).map(configExistante ->
        {
            configExistante.setNomPlateforme(configRecue.getNomPlateforme());
            configExistante.setTheme(configRecue.getTheme());
            configExistante.setLogoSociete(configRecue.getLogoSociete());
            Configuration saved = configRepository.save(configExistante);

            return ResponseEntity.ok(saved);

        }).orElse(ResponseEntity.notFound().build());
    }
}