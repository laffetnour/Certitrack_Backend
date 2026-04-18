package com.example.projetcertitrack.backend.controller;


import com.example.projetcertitrack.backend.config.JwtService;
import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.CandidatRepository;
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

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import com.example.projetcertitrack.backend.service.EmailService;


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
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final CandidatRepository candidatRepository;


    private final Map<String, RegisterRequest> pendingRegistrations = new HashMap<>();
    private final Map<String, String> verificationTokens = new HashMap<>();



    @PostMapping("/send-verification-link")
    public ResponseEntity<?> sendVerificationLink(@RequestBody RegisterRequest request) {
        if (userRepository.existsByEmailProfessionnel(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "EMAIL_EXISTS"));
        }
        String token = java.util.UUID.randomUUID().toString();

        // CRUCIAL : C'est ici qu'on met l'objet dans la map
        pendingRegistrations.put(token, request);
        verificationTokens.put(request.getUsername(), token);

        emailService.sendVerificationEmail(request.getUsername(), token);
        return ResponseEntity.ok(Map.of("token_debug", token)); // Ajoutez ceci pour tester dans Postman
    }

    /*@GetMapping("/verify")
    public ResponseEntity<?> verifyAccount(@RequestParam("token") String token) {
        // 1. On récupère l'objet RegisterRequest via le token
        RegisterRequest request = pendingRegistrations.get(token);

        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Le lien est invalide ou a expiré."));
        }

        // 2. Traitement et Sauvegarde en BDD
        Etablissement etab = etablissementRepository.findById(request.getEtablissementId())
                .orElseThrow(() -> new RuntimeException("Etablissement introuvable"));

        Specialite specialite = specialiteRepository.findById(request.getSpecialiteId())
                .orElseThrow(() -> new RuntimeException("Spécialité introuvable"));

        Utilisateur user = Utilisateur.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .emailProfessionnel(request.getUsername())
                .motDePasse(passwordEncoder.encode(request.getPassword()))
                .dateNais(LocalDate.parse(request.getDateNais()))
                .role(Role.Candidat)
                .statut(false) // Actif une fois vérifié
                .etablissements(List.of(etab))
                .specialite(specialite)
                .tenant(etab.getTenant())
                .build();

        // Gestion du Contact
        typeContact type = new typeContact();
        type.setNumTel(request.getNumTel());
        type.setEmailPersonnel(request.getEmailPersonnel());
        Contact contact = new Contact();
        contact.setType(type);
        contact.setUtilisateur(user);
        user.setContacts(List.of(contact));

        // SAUVEGARDE FINALE
        repository.save(user);

        emailService.sendThankYouEmail(user.getEmailProfessionnel(), user.getNom(), user.getPrenom());

        // 3. Nettoyage
        pendingRegistrations.remove(token);
        verificationTokens.remove(request.getUsername());

        return ResponseEntity.ok(Map.of("message", "Inscription validée et compte créé !"));
    }*/

    @GetMapping("/verify")
    public ResponseEntity<?> verifyAccount(@RequestParam("token") String token) {
        RegisterRequest request = pendingRegistrations.get(token);

        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Le lien est invalide ou a expiré."));
        }

        Etablissement etab = etablissementRepository.findById(request.getEtablissementId())
                .orElseThrow(() -> new RuntimeException("Etablissement introuvable"));

        Specialite specialite = specialiteRepository.findById(request.getSpecialiteId())
                .orElseThrow(() -> new RuntimeException("Spécialité introuvable"));


        Candidat candidat = new Candidat();
        candidat.setNom(request.getNom());
        candidat.setPrenom(request.getPrenom());
        candidat.setEmailProfessionnel(request.getUsername());
        candidat.setMotDePasse(passwordEncoder.encode(request.getPassword()));
        candidat.setDateNais(LocalDate.parse(request.getDateNais()));
        candidat.setRole(Role.Candidat);
        candidat.setStatut(false);
        candidat.setEtablissements(List.of(etab));
        candidat.setSpecialite(specialite);
        candidat.setTenant(etab.getTenant());


        candidat.setNbreEpreuve(0);


        typeContact type = new typeContact();
        type.setNumTel(request.getNumTel());
        type.setEmailPersonnel(request.getEmailPersonnel());
        Contact contact = new Contact();
        contact.setType(type);
        contact.setUtilisateur(candidat);
        candidat.setContacts(List.of(contact));


        candidatRepository.save(candidat);

        emailService.sendThankYouEmail(candidat.getEmailProfessionnel(), candidat.getNom(), candidat.getPrenom());

        pendingRegistrations.remove(token);
        verificationTokens.remove(request.getUsername());

        return ResponseEntity.ok(Map.of("message", "Inscription validée et compte candidat créé !"));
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
                //.idTenant(user.getTenant().getIdTenant())
                .idTenant(user.getTenant() != null ? user.getTenant().getIdTenant() : null)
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

