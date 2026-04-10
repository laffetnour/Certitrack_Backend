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

    public String generateCode() {
        return String.format("%06d", new Random().nextInt(999999));
    }

    public void sendCodeEmail(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Code de vérification CertiTrack");
        message.setText("Votre code de validation est : " + code);
        mailSender.send(message);
    }
}