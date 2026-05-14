package com.example.projetcertitrack.backend.controller;


import com.example.projetcertitrack.backend.config.JwtService;
import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.CandidatRepository;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.example.projetcertitrack.backend.repository.SpecialiteRepository;

import java.time.LocalDate;
import java.util.ArrayList;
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
    private final Map<String, String> passwordResetTokens = new HashMap<>();



    @PostMapping("/send-verification-link")
    public ResponseEntity<?> sendVerificationLink(@RequestBody RegisterRequest request) {
        if (userRepository.existsByEmailProfessionnel(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "EMAIL_EXISTS"));
        }
        String token = java.util.UUID.randomUUID().toString();
        pendingRegistrations.put(token, request);
        verificationTokens.put(request.getUsername(), token);

        emailService.sendVerificationEmail(request.getUsername(), token);
        return ResponseEntity.ok(Map.of("token_debug", token));
    }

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
        //candidat.setEtablissements(List.of(etab));
        candidat.setEtablissement(etab);
        candidat.setSpecialite(specialite);
        candidat.setTenant(etab.getTenant());
        candidat.setIdentifiantSpecifique(request.getIdentifiantSpecifique());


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
                .tenantLogo(user.getTenant() != null ? user.getTenant().getLogo() : null)
                .tenantBanniere(user.getTenant() != null ? user.getTenant().getBanniere() : null)
                .idTenant(user.getTenant() != null ? user.getTenant().getIdTenant() : null)
                //.etablissements(user.getEtablissements())
                .etablissement(user.getEtablissement())
                .build();
    }

    @PutMapping("/update-user")
    public ResponseEntity<?> updateUser(@RequestBody Utilisateur userDetails) {
        Utilisateur user = repository.findById(userDetails.getIdUtilisateur())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        user.setNom(userDetails.getNom());
        user.setPrenom(userDetails.getPrenom());
        user.setPhoto(userDetails.getPhoto());

        if (userDetails.getMotDePasse() != null && !userDetails.getMotDePasse().trim().isEmpty()) {
            user.setMotDePasse(passwordEncoder.encode(userDetails.getMotDePasse()));
        }

        if (userDetails.getContacts() != null && !userDetails.getContacts().isEmpty()) {

            Contact contactFront = userDetails.getContacts().get(0);

            if (user.getContacts() != null && !user.getContacts().isEmpty()) {

                Contact existingContact = user.getContacts().get(0);
                existingContact.setType(contactFront.getType());
            } else {

                contactFront.setUtilisateur(user);
                user.setContacts(new ArrayList<>(List.of(contactFront)));
            }
        }

        repository.save(user);




        return ResponseEntity.ok(user);
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        Utilisateur user = userRepository.findByEmailProfessionnel(email).orElse(null);

        if (user == null) {
            // Pour des raisons de sécurité, on peut répondre OK même si l'email n'existe pas
            // ou retourner une erreur explicite selon ton choix.
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "EMAIL_NOT_FOUND"));
        }

        String token = java.util.UUID.randomUUID().toString();
        passwordResetTokens.put(token, email);

        emailService.sendForgotPasswordEmail(email, token);
        return ResponseEntity.ok(Map.of("message", "EMAIL_SENT"));
    }

    @PostMapping("/verify-reset-identity")
    public ResponseEntity<?> verifyResetIdentity(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String emailSaisi = request.get("email");

        String emailAssocieAuToken = passwordResetTokens.get(token);

        if (emailAssocieAuToken == null) {
            return ResponseEntity.status(HttpStatus.GONE)
                    .body(Map.of("message", "Le lien a expiré ou est invalide."));
        }

        if (emailAssocieAuToken.equalsIgnoreCase(emailSaisi)) {
            return ResponseEntity.ok(Map.of("valid", true));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "L'email ne correspond pas au compte associé à ce lien."));
        }
    }

    @PostMapping("/reset-password-final")
    public ResponseEntity<?> resetPasswordFinal(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("password");

        if (newPassword == null || newPassword.length() < 6) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "PASSWORD_TOO_SHORT"));
        }

        String email = passwordResetTokens.get(token);
        if (email == null) {
            return ResponseEntity.status(HttpStatus.GONE).body(Map.of("message", "TOKEN_EXPIRED_OR_INVALID"));
        }

        Utilisateur user = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setMotDePasse(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        emailService.sendPasswordChangedEmail(email);
        passwordResetTokens.remove(token);

        return ResponseEntity.ok(Map.of("message", "PASSWORD_CHANGED_SUCCESSFULLY"));
    }
}

