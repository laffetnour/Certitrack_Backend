package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.CandidatRepository;
import com.example.projetcertitrack.backend.repository.InscriptionRepository;
import com.example.projetcertitrack.backend.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
public class InscriptionService {

    private final InscriptionRepository inscriptionRepo;
    private final SessionRepository sessionRepo;
    private final CandidatRepository candidatRepo;
    private final EmailService emailService;

    @Transactional
    public void inscrireCandidat(String email, Long sessionId) {
        List<Candidat> tous = candidatRepo.findAll();
        System.out.println("Nombre de candidats en base : " + tous.size());
        tous.forEach(c -> System.out.println("Candidat en base : [" + c.getEmailProfessionnel() + "]"));
        Candidat candidat = candidatRepo.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Erreur : Seuls les comptes candidats peuvent s'inscrire."));


        Session session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable."));


        if (inscriptionRepo.existsByCandidatAndSession(candidat, session)) {
            throw new RuntimeException("Vous êtes déjà inscrit à cette session.");
        }


        Inscription inscription = new Inscription();
        inscription.setCandidat(candidat);
        inscription.setSession(session);
        inscriptionRepo.save(inscription);


        ModuleTenant mt = session.getModuleTenant();
        String nomModule = mt.getModule().getNom();

        if (mt.isAvecTest()) {
            emailService.sendInscriptionEmailAvecTest(
                    candidat.getEmailProfessionnel(),
                    candidat.getPrenom(),
                    nomModule,
                    session.getDateFin()
            );
        } else {
            emailService.sendInscriptionEmailSansTest(
                    candidat.getEmailProfessionnel(),
                    candidat.getPrenom(),
                    nomModule,
                    mt.getSeuilScore()
            );
        }
    }

    public long compterInscriptionsCandidat(Long idCandidat) {
        return inscriptionRepo.countByCandidatIdUtilisateur(idCandidat);
    }
}