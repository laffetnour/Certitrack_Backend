package com.example.projetcertitrack.backend.controller;


import com.example.projetcertitrack.backend.config.JwtService;
import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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


    @PostMapping("/signup")
    public String register(@RequestBody RegisterRequest request) {
        Etablissement etab = etablissementRepository
                .findById(request.getEtablissementId())
                .orElseThrow(() -> new RuntimeException("Etablissement introuvable"));

        Specialite specialite = specialiteRepository
                .findById(request.getSpecialiteId())
                .orElseThrow(() -> new RuntimeException("Spécialité introuvable"));


        typeContact type = new typeContact();
        type.setNumTel(request.getNumTel());
        type.setEmailPersonnel(request.getEmailPersonnel());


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
                .specialite(specialite)
                .tenant(etab.getTenant())
                .build();


        contact.setUtilisateur(user);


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
                .idUtilisateur(user.getIdUtilisateur())
                .token(token)
                .username(user.getEmailProfessionnel())
                .role(user.getRole().name())
                .statut(user.isStatut())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .photo(user.getPhoto())
                .contacts(user.getContacts())
                .etablissements(user.getEtablissements())
                .build();
    }

    @PutMapping("/update-user")
    public ResponseEntity<?> updateUser(@RequestBody Utilisateur userDetails) {
        // 1. Récupérer l'utilisateur existant par son ID
        Utilisateur user = repository.findById(userDetails.getIdUtilisateur())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // 2. Mettre à jour les champs (nom, prenom, et surtout la photo)
        user.setNom(userDetails.getNom());
        user.setPrenom(userDetails.getPrenom());
        user.setPhoto(userDetails.getPhoto());

        // --- LOGIQUE POUR LE CONTACT (Embeddable) ---
        if (userDetails.getContacts() != null && !userDetails.getContacts().isEmpty()) {
            // On récupère le premier contact envoyé par le front
            Contact contactFront = userDetails.getContacts().get(0);

            if (user.getContacts() != null && !user.getContacts().isEmpty()) {
                // Si l'user a déjà un contact en BDD, on met à jour ses valeurs
                Contact existingContact = user.getContacts().get(0);
                existingContact.setType(contactFront.getType()); // Met à jour numTel et emailPersonnel
            } else {
                // Sinon on crée le nouveau contact et on lie l'utilisateur
                contactFront.setUtilisateur(user);
                user.setContacts(List.of(contactFront));
            }
        }

        repository.save(user);




        return ResponseEntity.ok(user);
    }

}

