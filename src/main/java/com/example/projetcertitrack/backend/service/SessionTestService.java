package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SessionTest;
import com.example.projetcertitrack.backend.entity.EtatSession;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.ModuleTenantRepository;
import com.example.projetcertitrack.backend.repository.SessionTestRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionTestService {

    private final SessionTestRepository sessionTestRepository;
    private final ModuleTenantRepository moduleTenantRepository;
    private final UserRepository utilisateurRepository;

    public List<SessionTest> getSessionsByModuleTenant(Long moduleTenantId) {
        return sessionTestRepository.findByModuleTenantId(moduleTenantId);
    }

    /*public List<SessionTest> getAllSessions() {
        return sessionTestRepository.findAll();
    }*/

    /*public void updateSessionStates() {
        List<SessionTest> sessions = sessionTestRepository.findAll();
        Date today = new Date();

        for (SessionTest s : sessions) {
            if (s.getDateFin().before(today)) {
                s.setEtat(EtatSession.cloturee);
            } else {
                s.setEtat(EtatSession.enCours);
            }
        }

        sessionTestRepository.saveAll(sessions);
    }*/

   /* public List<SessionTest> getAllSessions() {
        updateSessionStates();
        return sessionTestRepository.findAll();
    }*/

    public List<SessionTest> getSessionsByEtat(EtatSession etat) {
        return sessionTestRepository.findByEtat(etat);
    }




    /*@Transactional
    public SessionTest addSessionTest(Long moduleTenantId, SessionTest sessionTest) {

        ModuleTenant mt = moduleTenantRepository.findById(moduleTenantId)
                .orElseThrow(() -> new RuntimeException("ModuleTenant non trouvé"));

        Date today = new Date();

        // ✅ règle 1 : date début > aujourd'hui
        if (!sessionTest.getDateDebut().after(today)) {
            throw new RuntimeException("La date début doit être après aujourd'hui");
        }

        // ✅ règle 2 : date fin > date début
        if (!sessionTest.getDateFin().after(sessionTest.getDateDebut())) {
            throw new RuntimeException("Date fin doit être après date début");
        }

        // ✅ règle 3 : conflits même module
        List<SessionTest> conflicts = sessionTestRepository
                .findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        moduleTenantId,
                        sessionTest.getDateFin(),
                        sessionTest.getDateDebut()
                );

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Une session existe déjà dans cet intervalle pour ce module");
        }

        sessionTest.setModuleTenant(mt);

        // ✅ état automatique
        if (sessionTest.getDateFin().before(today)) {
            sessionTest.setEtat(EtatSession.cloturee);
        } else {
            sessionTest.setEtat(EtatSession.enCours);
        }

        return sessionTestRepository.save(sessionTest);
    }
*/

    @Transactional
    public SessionTest addSessionTest(Long moduleTenantId, SessionTest sessionTest, Long userId) {

        ModuleTenant mt = moduleTenantRepository.findById(moduleTenantId)
                .orElseThrow(() -> new RuntimeException("ModuleTenant non trouvé"));

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Utilisateur sans tenant");
        }

        Long userTenantId = user.getTenant().getIdTenant();

        // 🔥 SÉCURITÉ MULTI-TENANT
        if (!mt.getTenant().getIdTenant().equals(userTenantId)) {
            throw new RuntimeException("Accès interdit à ce module");
        }

        Date today = new Date();

        // ✅ règles métier (tu gardes ton code)
        if (!sessionTest.getDateDebut().after(today)) {
            throw new RuntimeException("La date début doit être après aujourd'hui");
        }

        if (!sessionTest.getDateFin().after(sessionTest.getDateDebut())) {
            throw new RuntimeException("Date fin doit être après date début");
        }

        // Dans SessionTestService.java
        List<SessionTest> conflicts = sessionTestRepository
                .findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        moduleTenantId,
                        sessionTest.getDateFin(),
                        sessionTest.getDateDebut()
                );

        if (conflicts != null && !conflicts.isEmpty()) {
            throw new RuntimeException("Une session existe déjà dans cet intervalle pour ce module");
        }

        sessionTest.setModuleTenant(mt);

        if (sessionTest.getDateFin().before(today)) {
            sessionTest.setEtat(EtatSession.cloturee);
        } else {
            sessionTest.setEtat(EtatSession.enCours);
        }

        return sessionTestRepository.save(sessionTest);
    }


    /*@Transactional
    public SessionTest updateSession(Long sessionId, SessionTest sessionUpdate) {

        SessionTest st = sessionTestRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        Date today = new Date();

        // ✅ règle 1 : date début > aujourd'hui
        if (!sessionUpdate.getDateDebut().after(today)) {
            throw new RuntimeException("La date début doit être après aujourd'hui");
        }

        // ✅ règle 2 : date fin > date début
        if (!sessionUpdate.getDateFin().after(sessionUpdate.getDateDebut())) {
            throw new RuntimeException("Date fin doit être après date début");
        }

        // ✅ règle 3 : vérifier conflits (EXCLURE session actuelle)
        List<SessionTest> conflicts = sessionTestRepository
                .findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        st.getModuleTenant().getId(),
                        sessionUpdate.getDateFin(),
                        sessionUpdate.getDateDebut()
                )
                .stream()
                .filter(s -> !s.getIdSessionTest().equals(sessionId)) // 🔥 IMPORTANT
                .toList();

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Conflit avec une autre session du même module");
        }

        // ✅ update champs
        st.setTitre(sessionUpdate.getTitre());
        st.setDateDebut(sessionUpdate.getDateDebut());
        st.setDateFin(sessionUpdate.getDateFin());
        st.setDureeMax(sessionUpdate.getDureeMax());
        st.setNbreQuestionTechnique(sessionUpdate.getNbreQuestionTechnique());
        st.setNbreQuestionComportementale(sessionUpdate.getNbreQuestionComportementale());

        // ✅ recalcul état
        if (st.getDateFin().before(today)) {
            st.setEtat(EtatSession.cloturee);
        } else {
            st.setEtat(EtatSession.enCours);
        }

        return sessionTestRepository.save(st);
    }*/

    @Transactional
    public SessionTest updateSession(Long sessionId, SessionTest sessionUpdate, Long userId) {

        SessionTest st = sessionTestRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Utilisateur sans tenant");
        }

        Long userTenantId = user.getTenant().getIdTenant();

        // 🔥 SÉCURITÉ MULTI-TENANT
        if (!st.getModuleTenant().getTenant().getIdTenant().equals(userTenantId)) {
            throw new RuntimeException("Accès interdit à cette session");
        }

        Date today = new Date();

        // ✅ règles métier (tu gardes ton code)
        if (!sessionUpdate.getDateDebut().after(today)) {
            throw new RuntimeException("La date début doit être après aujourd'hui");
        }

        if (!sessionUpdate.getDateFin().after(sessionUpdate.getDateDebut())) {
            throw new RuntimeException("Date fin doit être après date début");
        }

        List<SessionTest> conflicts = sessionTestRepository
                .findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        st.getModuleTenant().getId(),
                        sessionUpdate.getDateFin(),
                        sessionUpdate.getDateDebut()
                )
                .stream()
                .filter(s -> !s.getIdSessionTest().equals(sessionId))
                .toList();

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Conflit avec une autre session du même module");
        }

        // ✅ update
        st.setTitre(sessionUpdate.getTitre());
        st.setDateDebut(sessionUpdate.getDateDebut());
        st.setDateFin(sessionUpdate.getDateFin());
        st.setDureeMax(sessionUpdate.getDureeMax());
        st.setNbreQuestionTechnique(sessionUpdate.getNbreQuestionTechnique());
        st.setNbreQuestionComportementale(sessionUpdate.getNbreQuestionComportementale());

        if (st.getDateFin().before(today)) {
            st.setEtat(EtatSession.cloturee);
        } else {
            st.setEtat(EtatSession.enCours);
        }

        return sessionTestRepository.save(st);
    }




    public SessionTest getSessionById(Long sessionId) {
        return sessionTestRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));
    }

    /*@Transactional
    public void deleteSession(Long sessionId) {
        sessionTestRepository.deleteById(sessionId);
    }*/

    @Transactional
    public void deleteSession(Long sessionId, Long userId) {

        SessionTest st = sessionTestRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Utilisateur sans tenant");
        }

        Long userTenantId = user.getTenant().getIdTenant();

        // 🔥 SÉCURITÉ
        if (!st.getModuleTenant().getTenant().getIdTenant().equals(userTenantId)) {
            throw new RuntimeException("Accès interdit à cette session");
        }

        sessionTestRepository.delete(st);
    }

    public List<ModuleTenant> getActiveModulesByUserTenant(Long idUtilisateur) {
        // 1. Trouver l'utilisateur et son tenant
        Utilisateur user = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("L'utilisateur n'est rattaché à aucun établissement.");
        }

        // 2. Récupérer l'ID du tenant
        Long tenantId = user.getTenant().getIdTenant();

        // 3. Utiliser la méthode existante du repository pour filtrer
        return moduleTenantRepository.findActiveWithTest(tenantId);
    }

    /*public List<SessionTest> getSessionsByUserTenant(Long userId) {

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Utilisateur sans tenant");
        }

        Long tenantId = user.getTenant().getIdTenant();

        updateSessionStates();

        return sessionTestRepository.findByTenantId(tenantId);
    }*/

   /* public List<SessionTest> getSessionsByUserTenant(Long userId) {
        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Long tenantId = user.getTenant().getIdTenant();

        // On ne met à jour QUE les sessions de ce tenant spécifique
        updateSessionStatesByTenant(tenantId);

        return sessionTestRepository.findByTenantId(tenantId);
    }

    private void updateSessionStatesByTenant(Long tenantId) {
        List<SessionTest> sessions = sessionTestRepository.findByTenantId(tenantId);
        Date today = new Date();

        for (SessionTest s : sessions) {
            EtatSession nouvelEtat = s.getDateFin().before(today) ? EtatSession.cloturee : EtatSession.enCours;
            if (s.getEtat() != nouvelEtat) {
                s.setEtat(nouvelEtat);
                sessionTestRepository.save(s); // Sauvegarde uniquement si nécessaire
            }
        }
    }*/

    public List<SessionTest> getSessionsByUserTenant(Long userId) {

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Long tenantId = user.getTenant().getIdTenant();

        // ✅ NE PAS modifier la base dans un GET
        List<SessionTest> sessions = sessionTestRepository.findByTenantId(tenantId);

        Date today = new Date();

        for (SessionTest s : sessions) {
            if (s.getDateFin().before(today)) {
                s.setEtat(EtatSession.cloturee);
            } else {
                s.setEtat(EtatSession.enCours);
            }
        }

        return sessions;
    }
}