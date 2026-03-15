/*package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DirecteurService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    //  récupérer établissement du directeur connecté
    private String getNomEtablissement() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        Utilisateur directeur = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Directeur non trouvé"));

        return directeur.getNomEtablissement();
    }


    //  Liste administrateurs

    public List<UserReponse> getAdmins() {

        String nomEtab = getNomEtablissement();

        List<User> admins =
                userRepository.findByRoleAndNomEtablissement(
                        Role.ADMINISTRATEUR,
                        nomEtab
                );

        return admins.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


    //  Admin par ID

    public UserReponse getAdminById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (user.getRole() != Role.ADMINISTRATEUR) {
            throw new RuntimeException("Utilisateur n'est pas un administrateur");
        }

        return mapToDTO(user);
    }


    //  Créer admin

    public UserReponse createAdmin(CreateUserRequest request) {

        String nomEtab = getNomEtablissement();
        // Vérifier si username existe déjà
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("UTILISATEUR_EXISTE");
        }
        User admin = User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .nomEtablissement(nomEtab)
                .role(Role.ADMINISTRATEUR)
                .enabled(true)
                .build();

        return mapToDTO(userRepository.save(admin));
    }


    // Modifier admin

    public UserReponse updateAdmin(Long id, UpdateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setUsername(request.getUsername());

        return mapToDTO(userRepository.save(user));
    }


    //  Bloquer / Débloquer

    public UserReponse toggleStatus(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        user.setEnabled(!user.isEnabled());

        return mapToDTO(userRepository.save(user));
    }


    //  Supprimer

    public void deleteAdmin(Long id) {

        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Admin non trouvé");
        }

        userRepository.deleteById(id);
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


    //ajouett -----
    // Activer un admin
    public UserReponse activateAdmin(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));
        if (!user.isEnabled()) {
            user.setEnabled(true);
            userRepository.save(user);
        }
        return mapToDTO(user);
    }

    // Désactiver un admin
    public UserReponse deactivateAdmin(Long id) {
        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));
        if (user.isEnabled()) {
            user.setEnabled(false);
            userRepository.save(user);
        }
        return mapToDTO(user);
    }
}*/


package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DirecteurService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // récupérer établissement du directeur connecté
    private Etablissement getEtablissement() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur directeur = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Directeur non trouvé"));

        return directeur.getEtablissements().get(0);
    }

    // Liste administrateurs
    public List<UserReponse> getAdmins() {

        Etablissement etab = getEtablissement();

        List<Utilisateur> admins =
                userRepository.findByRoleAndEtablissements_IdEtab(
                        Role.adminEtab,
                        etab.getIdEtab()
                );

        return admins.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Admin par ID
    public UserReponse getAdminById(Long id) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (user.getRole() != Role.adminEtab) {
            throw new RuntimeException("Utilisateur n'est pas un administrateur");
        }

        return mapToDTO(user);
    }

    // Créer admin
    public UserReponse createAdmin(CreateUserRequest request) {

        Etablissement etab = getEtablissement();

        if (userRepository.existsByEmailProfessionnel(request.getUsername())) {
            throw new RuntimeException("UTILISATEUR_EXISTE");
        }

        Utilisateur admin = Utilisateur.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .emailProfessionnel(request.getUsername())
                .motDePasse(passwordEncoder.encode(request.getPassword()))
                .dateNais(request.getDateNais())
                .role(Role.adminEtab)
                .statut(true)
                .etablissements(List.of(etab))
                .build();

        return mapToDTO(userRepository.save(admin));
    }

    // Modifier admin
    public UserReponse updateAdmin(Long id, UpdateUserRequest request) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmailProfessionnel(request.getUsername());
        user.setDateNais(request.getDateNais());

        return mapToDTO(userRepository.save(user));
    }

    // Bloquer / Débloquer
    public UserReponse toggleStatus(Long id) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        user.setStatut(!user.isStatut());

        return mapToDTO(userRepository.save(user));
    }

    // Supprimer
    public void deleteAdmin(Long id) {

        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Admin non trouvé");
        }

        userRepository.deleteById(id);
    }

    // Mapper
    private UserReponse mapToDTO(Utilisateur user) {

        String nomEtab = user.getEtablissements() != null && !user.getEtablissements().isEmpty()
                ? user.getEtablissements().get(0).getNom()
                : null;

        return UserReponse.builder()
                .id(user.getIdUtilisateur())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .username(user.getEmailProfessionnel())
                .nomEtablissement(nomEtab)
                .role(user.getRole())
                .statut(user.isStatut())
                .dateNais(user.getDateNais())
                .build();
    }

    // Activer un admin
    public UserReponse activateAdmin(Long id) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (!user.isStatut()) {
            user.setStatut(true);
            userRepository.save(user);
        }

        return mapToDTO(user);
    }

    // Désactiver un admin
    public UserReponse deactivateAdmin(Long id) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (user.isStatut()) {
            user.setStatut(false);
            userRepository.save(user);
        }

        return mapToDTO(user);
    }
}