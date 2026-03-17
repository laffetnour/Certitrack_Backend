package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository userRepository;



    public long countCandidatsByEtablissement(Long idEtablissement) {
        // On filtre par le rôle CANDIDAT et l'ID de l'établissement
        List<Utilisateur> candidats = userRepository.findByRoleAndEtablissements_IdEtab(Role.Candidat, idEtablissement);
        return candidats.size();
    }
}
