package com.lms.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendEnrollmentConfirmation(
            String email,
            String courseTitle) {

        String mailUsername = System.getenv("MAIL_USERNAME");
        if (mailUsername == null || mailUsername.isBlank()) {
            log.info("Mail not configured; skipping enrollment confirmation to {}", email);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("Enrollment Confirmation");
        message.setText(
                "You have successfully enrolled in: "
                        + courseTitle
        );

        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.warn("Could not send enrollment confirmation to {}: {}", email, e.getMessage());
        }
    }
}
