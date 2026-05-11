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


        if (!user.isStatut()) {
            throw new DisabledException("USER_DISABLED");
        }


        boolean isSuperAdmin = user.getRole().name().equals("superAdmin");


        if (!isSuperAdmin && user.getTenant() != null && !user.getTenant().isStatut()) {
            throw new DisabledException("TENANT_DISABLED");
        }


        boolean isHighLevelAdmin = user.getRole().name().equals("adminTenant") ||
                user.getRole().name().equals("superAdmin");

        if (!isHighLevelAdmin) {

            /*boolean hasActiveEtab = user.getEtablissements().stream()
                    .anyMatch(Etablissement::isStatut);

            if (!hasActiveEtab) {

                throw new DisabledException("ETABLISSEMENT_DISABLED");
            }*/

            Etablissement etablissement = user.getEtablissement();

            if (user.getEtablissement() == null || !user.getEtablissement().isStatut()) {
                throw new DisabledException("ETABLISSEMENT_DISABLED");
            }
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmailProfessionnel())
                .password(user.getMotDePasse())
                .disabled(!user.isStatut())

                .authorities("ROLE_" + user.getRole().name())
                .build();
    }

}
