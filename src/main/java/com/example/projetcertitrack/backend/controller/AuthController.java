package com.example.projetcertitrack.backend.controller;


import com.example.projetcertitrack.backend.config.JwtService;
import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.example.projetcertitrack.backend.repository.SpecialiteRepository;

import java.time.LocalDate;
import java.util.List;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EtablissementRepository etablissementRepository;
    private final SpecialiteRepository specialiteRepository;

    // SIGNUP
    @PostMapping("/signup")
    public String register(@RequestBody RegisterRequest request) {
        Etablissement etab = etablissementRepository
                .findById(request.getEtablissementId())
                .orElseThrow(() -> new RuntimeException("Etablissement introuvable"));
    //ajouter----
        Specialite specialite = specialiteRepository
                .findById(request.getSpecialiteId())
                .orElseThrow(() -> new RuntimeException("Spécialité introuvable"));

        // création du typeContact
        typeContact type = new typeContact();
        type.setNumTel(request.getNumTel());
        type.setEmailPersonnel(request.getEmailPersonnel());

        // création du contact
        Contact contact = new Contact();
        contact.setType(type);

        Utilisateur user = Utilisateur.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .emailProfessionnel(request.getUsername())
                .motDePasse(passwordEncoder.encode(request.getPassword()))
                .dateNais(LocalDate.parse(request.getDateNais()))
                .role(Role.Candidat)
                .statut(false)
                .etablissements(List.of(etab))
                .specialite(specialite) // AJOUT
                .tenant(etab.getTenant())
                .build();

        // liaison contact -> utilisateur
        contact.setUtilisateur(user);

        // ajouter contact à l'utilisateur
        user.setContacts(List.of(contact));
        repository.save(user);
        return "Inscription réussie !";
    }


    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Utilisateur user = repository.findByEmailProfessionnel(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String token = jwtService.generateToken(
                user.getEmailProfessionnel(),
                user.getRole().name()
        );

        return LoginResponse.builder()
                .token(token)
                .username(user.getEmailProfessionnel())
                .role(user.getRole().name())
                .statut(user.isStatut())
                .nom(user.getNom())                         // AJOUT
                .prenom(user.getPrenom())                   // AJOUT
                .etablissements(user.getEtablissements())
                .build();
    }
}

