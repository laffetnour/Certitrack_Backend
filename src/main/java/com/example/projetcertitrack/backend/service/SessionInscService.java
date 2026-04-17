package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionInscService {

    private final SessionRepository sessionRepository;
    private final ModuleTenantRepository moduleTenantRepository;
    private final UserRepository userRepository;

    public List<Session> getMySessions(Long userId) {

        Utilisateur user = userRepository.findById(userId)
                .orElseThrow();

        Long tenantId = user.getTenant().getIdTenant();

        List<Session> sessions = sessionRepository.findByTenantId(tenantId);

        Date today = new Date();



        /*for (Session s : sessions) {

            if (today.before(s.getDateDebut())) {
                s.setEtat(EtatSession.planifiee);
            } else if (today.after(s.getDateFin())) {
                s.setEtat(EtatSession.cloturee);
            } else {
                s.setEtat(EtatSession.enCours);
            }
        }*/
        sessions.forEach(Session::updateEtat);

        return sessions;
    }

    public List<Session> getByModule(Long moduleId) {
        List<Session> sessions = sessionRepository.findByModuleTenantId(moduleId);
        Date today = new Date();

        // 🔥 Ajoutez cette boucle pour calculer l'état avant de renvoyer la liste

        /*for (Session s : sessions) {

            if (today.before(s.getDateDebut())) {
                s.setEtat(EtatSession.planifiee);
            } else if (today.after(s.getDateFin())) {
                s.setEtat(EtatSession.cloturee);
            } else {
                s.setEtat(EtatSession.enCours);
            }
        }*/
        sessions.forEach(Session::updateEtat);
        return sessions;
    }

    public Session addSession(Long moduleTenantId, Session session, Long userId) {

        ModuleTenant mt = moduleTenantRepository.findById(moduleTenantId)
                .orElseThrow();

        if (!mt.isEstActif()) {
            throw new RuntimeException("Vous devez activer le module avant d'ajouter une session.");
        }

        Utilisateur user = userRepository.findById(userId)
                .orElseThrow();

        if (!mt.getTenant().getIdTenant().equals(user.getTenant().getIdTenant())) {
            throw new RuntimeException("Accès interdit");
        }

        Date today = new Date();

        if (!session.getDateDebut().after(today)) {
            throw new RuntimeException("Date début invalide");
        }

        if (!session.getDateFin().after(session.getDateDebut())) {
            throw new RuntimeException("Date fin invalide");
        }

        // conflict
        List<Session> conflicts =
                sessionRepository.findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        moduleTenantId,
                        session.getDateFin(),
                        session.getDateDebut()
                );

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Conflit de session");
        }

        // ✅ logique avecTest
        if (!mt.isAvecTest()) {
            session.setDureeMax(null);
            session.setNbreQuestionTechnique(null);
        }

        session.setModuleTenant(mt);




        return sessionRepository.save(session);
    }

    public Session updateSession(Long id, Session updated, Long userId) {

        Session s = sessionRepository.findById(id).orElseThrow();

        Date today = new Date();

        if (!updated.getDateDebut().after(today)) {
            throw new RuntimeException("Date début invalide");
        }

        if (!updated.getDateFin().after(updated.getDateDebut())) {
            throw new RuntimeException("Date fin invalide");
        }

        s.setTitre(updated.getTitre());
        s.setDateDebut(updated.getDateDebut());
        s.setDateFin(updated.getDateFin());
        s.setDureeMax(updated.getDureeMax());
        s.setNbreQuestionTechnique(updated.getNbreQuestionTechnique());




        return sessionRepository.save(s);
    }
    public void deleteSession(Long id, Long userId) {
        sessionRepository.deleteById(id);
    }
    public List<ModuleTenant> getModules(Long userId) {

        Utilisateur user = userRepository.findById(userId).orElseThrow();
        Long tenantId = user.getTenant().getIdTenant();

        return moduleTenantRepository.findActiveByTenantId(tenantId);
    }
}