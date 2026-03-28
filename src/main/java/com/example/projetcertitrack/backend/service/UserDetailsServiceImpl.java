package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        var user = repository.findByEmailProfessionnel(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec : " + username));

        // 1. Vérification du statut global de l'utilisateur (le booléen 'statut' sur l'entité User)
        if (!user.isStatut()) {
            throw new DisabledException("USER_DISABLED");
        }

//************
        boolean isSuperAdmin = user.getRole().name().equals("superAdmin");

        // ✅ TENANT (avec exception)
        if (!isSuperAdmin && user.getTenant() != null && !user.getTenant().isStatut()) {
            throw new DisabledException("TENANT_DISABLED");
        }

        // 2. Logique spécifique aux établissements
        // On NE bloque PAS l'Admin Tenant et le Super Admin, même si leurs établissements sont "false"
        boolean isHighLevelAdmin = user.getRole().name().equals("adminTenant") ||
                user.getRole().name().equals("superAdmin");

        if (!isHighLevelAdmin) {
            // Pour les Directeurs, Candidats, etc. :
            // On vérifie s'ils ont AU MOINS un établissement actif
            boolean hasActiveEtab = user.getEtablissements().stream()
                    .anyMatch(Etablissement::isStatut);

            if (!hasActiveEtab) {
                // Cette exception sera catchée par votre frontend Angular
                throw new DisabledException("ETABLISSEMENT_DISABLED");
            }
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmailProfessionnel())
                .password(user.getMotDePasse())
                .disabled(!user.isStatut())
                //.authorities("USER")
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }

}
