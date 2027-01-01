package com.petconnect.notification.consumer;

import com.petconnect.notification.config.RabbitMQConfig;
import com.petconnect.notification.event.*;
import com.petconnect.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listens to every PetConnect RabbitMQ queue and sends the appropriate email.
 *
 * Each method is triggered automatically when a message arrives on its queue.
 * The JSON message is deserialized into the matching event class by the
 * Jackson2JsonMessageConverter configured in RabbitMQConfig.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final EmailService emailService;

    // ── User registered ───────────────────────────────────────────────────

    @RabbitListener(queues = RabbitMQConfig.USER_REGISTERED_QUEUE)
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Received user.registered event for [{}]", event.getEmail());

        String subject = "Welcome to PetConnect, " + event.getFirstName() + "!";
        String body = String.format(
                "Hi %s,\n\n" +
                "Welcome to PetConnect! Your account has been created successfully.\n\n" +
                "Role: %s\n\n" +
                "You can now log in and start using the platform.\n\n" +
                "The PetConnect Team",
                event.getFirstName(),
                event.getRole()
        );

        emailService.send(event.getEmail(), subject, body);
    }

    // ── Lost & Found report created ───────────────────────────────────────

    @RabbitListener(queues = RabbitMQConfig.SIGNALEMENT_CREATED_QUEUE)
    public void handleSignalementCreated(SignalementCreatedEvent event) {
        log.info("Received signalement.created event for report [{}]", event.getSignalementId());

        String type = event.getType().equals("LOST") ? "lost" : "found";
        String subject = "Your " + type + " pet report has been submitted";
        String body = String.format(
                "Hi %s,\n\n" +
                "Your report has been successfully submitted.\n\n" +
                "Report ID: %d\n" +
                "Type: %s\n" +
                "Animal: %s\n\n" +
                "We hope your pet is found soon.\n\n" +
                "The PetConnect Team",
                event.getReporterFirstName(),
                event.getSignalementId(),
                event.getType(),
                event.getEspece()
        );

        emailService.send(event.getReporterEmail(), subject, body);
    }

    // ── Adoption request submitted ─────────────────────────────────────────

    @RabbitListener(queues = RabbitMQConfig.ADOPTION_SUBMITTED_QUEUE)
    public void handleAdoptionSubmitted(AdoptionRequestSubmittedEvent event) {
        log.info("Received adoption.request.submitted event for request [{}]", event.getRequestId());

        // Email to the applicant
        emailService.send(
                event.getApplicantEmail(),
                "Your adoption request has been submitted",
                String.format(
                        "Hi %s,\n\n" +
                        "Your adoption request for %s has been submitted successfully.\n\n" +
                        "Request ID: %d\n\n" +
                        "The shelter will review your request and get back to you.\n\n" +
                        "The PetConnect Team",
                        event.getApplicantFirstName(),
                        event.getPetName(),
                        event.getRequestId()
                )
        );

        // Email to the shelter
        emailService.send(
                event.getShelterEmail(),
                "New adoption request for " + event.getPetName(),
                String.format(
                        "Hello,\n\n" +
                        "You have a new adoption request for %s.\n\n" +
                        "Request ID: %d\n" +
                        "Applicant: %s\n\n" +
                        "Please log in to review and respond to this request.\n\n" +
                        "The PetConnect Team",
                        event.getPetName(),
                        event.getRequestId(),
                        event.getApplicantFirstName()
                )
        );
    }

    // ── Adoption request approved ──────────────────────────────────────────

    @RabbitListener(queues = RabbitMQConfig.ADOPTION_APPROVED_QUEUE)
    public void handleAdoptionApproved(AdoptionRequestDecidedEvent event) {
        log.info("Received adoption.request.approved event for request [{}]", event.getRequestId());

        emailService.send(
                event.getApplicantEmail(),
                "Your adoption request has been approved!",
                String.format(
                        "Hi %s,\n\n" +
                        "Great news! Your adoption request for %s has been APPROVED.\n\n" +
                        "Request ID: %d\n\n" +
                        "The shelter will contact you with the next steps.\n\n" +
                        "Congratulations!\n\n" +
                        "The PetConnect Team",
                        event.getApplicantFirstName(),
                        event.getPetName(),
                        event.getRequestId()
                )
        );
    }

    // ── Adoption request rejected ──────────────────────────────────────────

    @RabbitListener(queues = RabbitMQConfig.ADOPTION_REJECTED_QUEUE)
    public void handleAdoptionRejected(AdoptionRequestDecidedEvent event) {
        log.info("Received adoption.request.rejected event for request [{}]", event.getRequestId());

        emailService.send(
                event.getApplicantEmail(),
                "Update on your adoption request",
                String.format(
                        "Hi %s,\n\n" +
                        "We're sorry to inform you that your adoption request for %s " +
                        "has not been approved at this time.\n\n" +
                        "Request ID: %d\n\n" +
                        "Please feel free to browse other available pets on PetConnect.\n\n" +
                        "The PetConnect Team",
                        event.getApplicantFirstName(),
                        event.getPetName(),
                        event.getRequestId()
                )
        );
    }
}
