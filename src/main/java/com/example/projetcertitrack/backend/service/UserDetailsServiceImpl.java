package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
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

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmailProfessionnel())
                .password(user.getMotDePasse())
                .disabled(!user.isStatut())
                //.authorities("USER")
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }
}
