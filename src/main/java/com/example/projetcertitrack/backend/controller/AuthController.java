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

    private final Map<String, String> verificationCodes = new HashMap<>();


    /*@PostMapping("/send-otp")
// On utilise Map<String, String> pour recevoir l'email proprement du front
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email == null) return ResponseEntity.badRequest().body("Email requis");

        String code = emailService.generateCode();
        verificationCodes.put(email, code);
        emailService.sendCodeEmail(email, code);

        return ResponseEntity.ok(Map.of("message", "Code envoyé avec succès"));
    }*/


    @PostMapping("/send-otp")
    public ResponseEntity<?> sendCode(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");

        // 1. Force la suppression de l'ancien code s'il existe
        verificationCodes.remove(email);

        // 2. Génère et stocke le nouveau
        String code = emailService.generateCode();
        verificationCodes.put(email, code);

        emailService.sendCodeEmail(email, code);
        return ResponseEntity.ok(Map.of("message", "Nouveau code envoyé"));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        String storedCode = verificationCodes.get(request.getUsername());
        if (storedCode == null || !storedCode.equals(request.getVerificationCode())) {
            return ResponseEntity.badRequest().body("Code de vérification incorrect ou expiré.");
        }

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
        verificationCodes.remove(request.getUsername());

        return ResponseEntity.ok(Map.of("message", "Inscription réussie !"));
        //return "Inscription réussie !";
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

