package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.SessionExamen;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public String generateVerificationToken() {
        return java.util.UUID.randomUUID().toString();
    }

    public void sendVerificationEmail(String to, String token) {
        String link = "http://localhost:4200/login?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Création du compte CertiTrack");
        message.setText(" Cliquez sur le lien suivant pour s'inscrire au plateforme  : \n" + link);

        mailSender.send(message);
    }

    public void sendThankYouEmail(String to, String nom, String prenom) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Bienvenue chez CertiTrack - Inscription enregistrée");

        String texte = String.format(

                        "Nous vous remercions pour votre inscription sur la plateforme CertiTrack.\n\n" +
                        "Votre adresse e-mail a été vérifiée avec succès ." +
                        "Dès que votre administrateur aura validé votre compte, vous recevrez un nouvel e-mail de confirmation vous invitant à vous connecter.\n\n" +
                        "Merci de votre patience.\n\n" +
                        "L'équipe CertiTrack.",
                prenom, nom
        );

        message.setText(texte);
        mailSender.send(message);
    }

    public void sendStatusUpdateEmail(String to, String nom, String prenom, boolean isActivated) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);

        if (isActivated) {
            message.setSubject("Activation de votre compte CertiTrack");
            message.setText(String.format(
                    "Bonjour %s %s,\n\n" +
                            "Nous avons le plaisir de vous informer que l'administrateur de votre établissement a activé votre compte CertiTrack.\n\n" +
                            "Vous pouvez dès à présent vous connecter à la plateforme en utilisant vos identifiants.\n\n" +
                            "Lien de connexion : http://localhost:4200/login\n\n" +
                            "L'équipe CertiTrack.",
                    prenom, nom
            ));
        } else {
            message.setSubject("Désactivation de votre compte CertiTrack");
            message.setText(String.format(
                    "Bonjour %s %s,\n\n" +
                            "Nous vous informons que l'administrateur de votre établissement a désactivé votre accès à la plateforme CertiTrack.\n\n" +
                            "Si vous pensez qu'il s'agit d'une erreur, veuillez contacter le responsable de votre établissement.\n\n" +
                            "L'équipe CertiTrack.",
                    prenom, nom
            ));
        }

        mailSender.send(message);
    }


    public void sendInscriptionEmailAvecTest(String to, String prenom, String nomModule, Date dateLimite) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("🚨 Action requise : Test d'admission pour " + nomModule);


        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        String dateAffichee = formatter.format(dateLimite);

        String lienTest = "http://localhost:4200/login" + nomModule.toLowerCase().replace(" ", "-");

        String texte = String.format(
                "Bonjour %s,\n\n" +
                        "Vous avez effectué une inscription dans le module : %s.\n\n" +
                        "⚠️ IMPORTANT : Vous devez impérativement passer votre test d'admission avant le : %s.\n\n" +
                        "Voici le lien pour accéder au test : %s\n\n" +
                        "Remarque : Le classement final se basera sur le score obtenu, votre âge et la durée de réalisation.\n\n" +
                        "Bonne chance !\n" +
                        "L'équipe CertiTrack.",
                prenom, nomModule, dateAffichee, lienTest
        );

        message.setText(texte);
        mailSender.send(message);
    }

    public void sendInscriptionEmailSansTest(String to, String prenom, String nomModule, Integer scoreSeuil) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Confirmation d'inscription au module " + nomModule);

        String texte = String.format(
                "Bonjour %s,\n\n" +
                        "Merci pour votre inscription dans le module : %s.\n" +
                        "Un e-mail vous sera envoyé prochainement contenant vos coordonnées d'accès à votre compte GMetrix pour les cours et les simulateurs.\n\n" +
                        "Remarque : Votre score de simulateur doit au minimum atteindre le score du module (%d%%).\n\n" +
                        "L'équipe CertiTrack.",
                prenom, nomModule, scoreSeuil
        );

        message.setText(texte);
        mailSender.send(message);
    }


    public void sendReservationEmail(String to, SessionExamen session, String module) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("✅ Confirmation de réservation d'examen");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        String texte =
                "Bonjour,\n\n" +
                        "Votre réservation est confirmée.\n\n" +
                        "📘 Module : " + module + "\n" +
                        "📅 Date : " + session.getDateHeureExamen().format(formatter) + "\n" +
                        "📍 Centre : " + session.getCentreExamen() + "\n" +
                        "🌐 Langue : " + session.getLangue() + "\n" +
                        "🔐 Code accès : " + session.getCodeAcces() + "\n\n" +
                        "Bonne chance !";

        message.setText(texte);

        mailSender.send(message);
    }

    public void sendReminderEmail(String to, SessionExamen session, String module, String type) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("🔔 " + type + " - Examen CertiTrack");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        String texte =
                "Bonjour,\n\n" +
                        "Rappel important pour votre examen.\n\n" +
                        "📘 Module : " + module + "\n" +
                        "📅 Date : " + session.getDateHeureExamen().format(formatter) + "\n" +
                        "📍 Centre : " + session.getCentreExamen() + "\n" +
                        "🌐 Langue : " + session.getLangue() + "\n" +
                        "🔐 Code accès : " + session.getCodeAcces() + "\n\n" +
                        "Type de rappel : " + type;

        message.setText(texte);

        mailSender.send(message);
    }


    public void sendForgotPasswordEmail(String to, String token) {
        String link = "http://localhost:4200/reset-password?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Réinitialisation de votre mot de passe - CertiTrack");
        message.setText("Vous avez demandé la réinitialisation de votre mot de passe.\n" +
                "Veuillez cliquer sur le lien ci-dessous pour entrer un nouveau mot de passe :\n" + link);

        mailSender.send(message);
    }

    public void sendPasswordChangedEmail(String to) {
        String loginLink = "http://localhost:4200/login";
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Mot de passe modifié avec succès");
        message.setText("Votre mot de passe a été modifié. Vous pouvez maintenant vous connecter ici : " + loginLink);
        mailSender.send(message);
    }


}