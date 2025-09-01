package com.congeplus.congesplus.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(String to, String status) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("blelomnia1@gmail.com");
        message.setTo(to);
        message.setSubject("Mise à jour de votre demande de congé");
        message.setText("Bonjour,\n\nVotre demande a été " + status + ".");
        mailSender.send(message);
    }
}

