package com.ramilastanli.silent_signals.sos.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendSosFallbackEmail(String to, String sender, String msg, double lat, double lon) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("TƏCİLİ SOS SİQNALI!");
            message.setText(sender + " təhlükədədir!\nMesaj: " + msg +
                    "\nKoordinatlar: " + lat + ", " + lon);

            mailSender.send(message);
            log.info("Email uğurla göndərildi: {}", to);
        } catch (Exception e) {
            log.error("Email göndərilərkən xəta: {}", e.getMessage());
        }
    }

    @Async
    public void sendSafeFallbackEmail(String to,String senderName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Tehluke bitdi: "+senderName);
        message.setText("Salam, \n\n" + senderName + " artıq təhlükəsizlikdə olduğunu bildirdi. " +
                "Canlı izləmə dayandırıldı.");
        mailSender.send(message);
    }

    @Async
    public void sendSimpleEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            log.info("Bildiriş emaili uğurla göndərildi: {}", to);
        } catch (Exception e) {
            log.error("Email göndərilərkən xəta ({}): {}", to, e.getMessage());
        }
    }
}