package com.petconnect.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * PetConnect – Notification Service.
 *
 * Listens to RabbitMQ queues and sends emails via Mailtrap.
 *
 * Queues consumed:
 *   - user.registered
 *   - signalement.created
 *   - adoption.request.submitted
 *   - adoption.request.approved
 *   - adoption.request.rejected
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
