package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Specialite;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.SpecialiteRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DirecteurService
{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private SpecialiteRepository specialiteRepository;

    @Autowired
    private EtablissementRepository etablissementRepository;


    public List<UserReponse> getAdmins()
    {
        Etablissement etab = getEtablissement();
        List<Utilisateur> admins =
                userRepository.findByRoleAndEtablissement_IdEtab(
                        Role.adminEtab,
                        etab.getIdEtab()
                );

        return admins.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


    public UserReponse getAdminById(Long id)
    {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (user.getRole() != Role.adminEtab)
        {
            throw new RuntimeException("Utilisateur n'est pas un administrateur");
        }

        return mapToDTO(user);
    }


    public UserReponse createAdmin(CreateUserRequest request, Long idEtab)
    {
        String email = request.getUsername().trim().toLowerCase();

        if (userRepository.existsByEmailProfessionnel(email))
        {
            throw new RuntimeException("UTILISATEUR_EXISTE");
        }

        Etablissement etab = etablissementRepository.findById(idEtab)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable"));


        Utilisateur admin = Utilisateur.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .emailProfessionnel(email)
                .motDePasse(passwordEncoder.encode(request.getPassword()))
                .dateNais(request.getDateNais())
                .role(Role.adminEtab)
                .statut(true)
                .etablissement(etab)
                .tenant(etab.getTenant())
                .build();

        Utilisateur saved = userRepository.save(admin);
        return mapToDTO(saved);
    }


    public UserReponse updateAdmin(Long id, UpdateUserRequest request)
    {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmailProfessionnel(request.getUsername());
        user.setDateNais(request.getDateNais());

        return mapToDTO(userRepository.save(user));
    }


    public UserReponse toggleStatus(Long id)
    {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        user.setStatut(!user.isStatut());

        return mapToDTO(userRepository.save(user));
    }


    public void deleteAdmin(Long id)
    {

        if (!userRepository.existsById(id))
        {
            throw new RuntimeException("Admin non trouvé");
        }

        userRepository.deleteById(id);
    }


    private UserReponse mapToDTO(Utilisateur user)
    {

        EtablissementDto etablissementDto = user.getEtablissement() != null
                ? EtablissementDto.builder()
                .id(user.getEtablissement().getIdEtab())
                .nom(user.getEtablissement().getNom())
                .build()
                : null;

        return UserReponse.builder()
                .id(user.getIdUtilisateur())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .username(user.getEmailProfessionnel())
                .nomEtablissement(user.getEtablissement() != null
                        ? user.getEtablissement().getNom()
                        : "Non assigné")

                .etablissement(etablissementDto)
                .role(user.getRole())
                .statut(user.isStatut())
                .dateNais(user.getDateNais())

                .build();
    }

    public UserReponse activateAdmin(Long id)
    {

        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (!user.isStatut())
        {
            user.setStatut(true);
            userRepository.save(user);
        }

        return mapToDTO(user);
    }


    public UserReponse deactivateAdmin(Long id)
    {
        Utilisateur user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (user.isStatut())
        {
            user.setStatut(false);
            userRepository.save(user);
        }

        return mapToDTO(user);
    }


    public List<Specialite> getSpecialites()
    {
        Etablissement etab = getEtablissement();
        return specialiteRepository.findByEtablissements_IdEtab(etab.getIdEtab());
    }

    public Specialite addSpecialite(String nom, Long idEtab)
    {
        Etablissement etab = etablissementRepository.findById(idEtab)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable avec l'ID : " + idEtab));

        Specialite specialite = new Specialite();
        specialite.setNom(nom);
        specialite.setStatut(true);
        specialite = specialiteRepository.save(specialite);
        etab.getSpecialites().add(specialite);
        etablissementRepository.save(etab);

        return specialite;
    }

    public Specialite updateSpecialite(Long id, String nom)
    {

        Specialite sp = specialiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Specialité non trouvée"));

        sp.setNom(nom);

        return specialiteRepository.save(sp);
    }


    public Specialite toggleSpecialite(Long id)
    {

        Specialite sp = specialiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Specialité non trouvée"));

        sp.setStatut(!sp.isStatut());

        return specialiteRepository.save(sp);
    }

    public void deleteSpecialite(Long id, Long idEtab)
    {

        Specialite sp = specialiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Specialité non trouvée"));

        Etablissement etab = etablissementRepository.findById(idEtab)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable"));


        etab.getSpecialites().remove(sp);
        etablissementRepository.save(etab);


        specialiteRepository.delete(sp);
    }

    public Specialite activateSpecialite(Long id)
    {
        Specialite sp = specialiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée"));

        if (!sp.isStatut()) {
            sp.setStatut(true);
        }

        return specialiteRepository.save(sp);
    }

    public Specialite deactivateSpecialite(Long id)
    {
        Specialite sp = specialiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée"));

        if (sp.isStatut()) {
            sp.setStatut(false);
        }

        return specialiteRepository.save(sp);
    }


    public Etablissement getCurrentEtablissement()
    {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur user = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return user.getEtablissement();
    }

    public long countAdmins(Long idEtab)
    {
        return userRepository.countByRoleAndEtablissement_IdEtab(Role.adminEtab, idEtab);
    }

    public long countCandidats(Long idEtab)
    {
        return userRepository.countByRoleAndEtablissement_IdEtab(Role.Candidat, idEtab);
    }

    private Etablissement getEtablissement()
    {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur directeur = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Directeur non trouvé"));

        if (directeur.getEtablissement() == null)
        {
            throw new RuntimeException("Aucun établissement trouvé");
        }

        return directeur.getEtablissement();
    }


    public long countSpecialites(Long idEtab)
    {
        return specialiteRepository.countByEtablissements_IdEtab(idEtab);
    }


    public List<Specialite> getSpecialitesByEtab(Long idEtab)
    {
        return specialiteRepository.findByEtablissements_IdEtab(idEtab);
    }

    public List<UserReponse> getAdminsByEtab(Long idEtab)
    {
        List<Utilisateur> admins = userRepository.findByRoleAndEtablissement_IdEtab(Role.adminEtab, idEtab);
        return admins.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public Etablissement getEtablissementById(Long idEtab)
    {
        return etablissementRepository.findById(idEtab)
                .orElseThrow(() -> new RuntimeException("Établissement non trouvé avec l'ID : " + idEtab));
    }

}