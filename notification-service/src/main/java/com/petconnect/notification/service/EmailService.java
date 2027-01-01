package com.petconnect.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends plain-text emails via the configured mail server (Mailtrap in dev).
 * All notification logic calls this service — nothing talks to JavaMailSender directly.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void send(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@petconnect.com");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to [{}] subject: [{}]", to, subject);
        } catch (Exception e) {
            // Log the error but do not crash — a failed email must never
            // roll back the business operation that triggered it.
            log.error("Failed to send email to [{}]: {}", to, e.getMessage());
        }
    }
}
