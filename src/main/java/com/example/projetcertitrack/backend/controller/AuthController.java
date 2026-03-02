package com.example.projetcertitrack.backend.controller;


import com.example.projetcertitrack.backend.config.JwtService;
import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.User;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // SIGNUP
    @PostMapping("/signup")
    public String register(@RequestBody RegisterRequest request) {
        User user = User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .nomEtablissement(request.getNomEtablissement())
                .role(Role.CANDIDAT)
                .enabled(false)
                .build();
        repository.save(user);
        return "Inscription réussie !";
    }

    // LOGIN
    /*@PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        User user = repository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (!user.isEnabled()) {
            throw new DisabledException("Compte non validé");
        }
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        String role = user.getRole() != null ? user.getRole().name() : "CANDIDAT";

        return LoginResponse.builder()
                .username(user.getUsername())
                .role(role)
                .enabled(user.isEnabled()) // Important

                .build();
    }*/

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        User user = repository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        //String token = jwtService.generateToken(user.getUsername());
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());

        return LoginResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .enabled(user.isEnabled())
                .build();
    }
    }

