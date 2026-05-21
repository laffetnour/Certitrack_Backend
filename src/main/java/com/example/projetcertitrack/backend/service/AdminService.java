package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.StatDTO;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.CandidatRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
@Service
@RequiredArgsConstructor
public class AdminService
{
    private final UserRepository userRepository;
    private final CandidatRepository candidatRepository;

    public long countCandidatsByEtablissement(Long idEtablissement)
    {
        List<Utilisateur> candidats = userRepository.findByRoleAndEtablissement_IdEtab(Role.Candidat, idEtablissement);
        return candidats.size();
    }

    public List<StatDTO> getStatsModules(Long idEtab)
    {
        return candidatRepository.countInscriptionsByModule(idEtab);
    }

    public List<StatDTO> getStatsSpecialites(Long idEtab)
    {
        return candidatRepository.countInscriptionsBySpecialite(idEtab);
    }

}
