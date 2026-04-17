package com.example.projetcertitrack.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    // On génère un token UUID sécurisé plutôt qu'un code à 6 chiffres
    public String generateVerificationToken() {
        return java.util.UUID.randomUUID().toString();
    }

    public void sendVerificationEmail(String to, String token) {
        // L'URL vers laquelle l'utilisateur sera redirigé
        String link = "http://localhost:4200/login?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Création du compte CertiTrack");
        message.setText(" Cliquez sur le lien suivant pour s'inscrire au plateforme  : \n" + link);

        mailSender.send(message);
    }

    // Dans EmailService.java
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

}