package com.example.projetcertitrack.backend.service;
import com.example.projetcertitrack.backend.dto.CreateUserRequest;
import com.example.projetcertitrack.backend.dto.UpdateUserRequest;
import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminTenantService {

    private final UserRepository userRepository;
    private final EtablissementRepository etablissementRepository;
    private final PasswordEncoder passwordEncoder;

    // ✅ CREATE
    public Utilisateur createDirecteur(CreateUserRequest request, Tenant tenant) {

        if (userRepository.existsByEmailProfessionnel(request.getUsername())) {
            throw new RuntimeException("Email déjà utilisé");
        }

        Etablissement etab = etablissementRepository.findById(request.getEtablissementId())
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        // 🔒 sécurité multi-tenant
        if (!etab.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès interdit à cet établissement");
        }

        Utilisateur directeur = Utilisateur.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .emailProfessionnel(request.getUsername())
                .motDePasse(passwordEncoder.encode(request.getPassword()))
                .dateNais(request.getDateNais())
                .role(Role.directeurEtab)
                .statut(true)
                .tenant(tenant)
                .etablissements(List.of(etab))
                .build();

        return userRepository.save(directeur);
    }

    // ✅ GET
    public List<Utilisateur> getDirecteurs(Tenant tenant) {
        return userRepository.findByRoleAndTenant_IdTenant(
                Role.directeurEtab,
                tenant.getIdTenant()
        );
    }

    // ✅ UPDATE
    public Utilisateur updateDirecteur(Long id, UpdateUserRequest request, Tenant tenant) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Directeur non trouvé"));

        if (!user.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmailProfessionnel(request.getUsername());
        user.setDateNais(request.getDateNais());

        return userRepository.save(user);
    }

    // ✅ TOGGLE
    /*public Utilisateur toggleStatus(Long id, Tenant tenant) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Directeur non trouvé"));

        if (!user.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        user.setStatut(!user.isStatut());
        return userRepository.save(user);
    }*/

    public Utilisateur toggleStatus(Long id, Tenant tenant) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Directeur non trouvé"));

        if (!user.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        boolean newStatus = !user.isStatut();
        user.setStatut(newStatus);

        Utilisateur saved = userRepository.saveAndFlush(user); // 🔥 IMPORTANT

        return saved;
    }

    // ✅ DELETE
    public void deleteDirecteur(Long id, Tenant tenant) {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Directeur non trouvé"));

        if (!user.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
            throw new RuntimeException("Accès refusé");
        }

        userRepository.delete(user);
    }
    public void deleteMultiple(List<Long> ids, Tenant tenant) {
        List<Utilisateur> users = userRepository.findAllById(ids);

        users.forEach(u -> {
            if (!u.getTenant().getIdTenant().equals(tenant.getIdTenant())) {
                throw new RuntimeException("Accès refusé");
            }
        });

        userRepository.deleteAll(users);
    }

    public void activateMultiple(List<Long> ids, Tenant tenant) {
        List<Utilisateur> users = userRepository.findAllById(ids);

        users.forEach(u -> {
            u.setStatut(true);
        });

        userRepository.saveAllAndFlush(users);
    }

    public void deactivateMultiple(List<Long> ids, Tenant tenant) {
        List<Utilisateur> users = userRepository.findAllById(ids);

        users.forEach(u -> {
            u.setStatut(false);
        });

        userRepository.saveAllAndFlush(users);
    }
}