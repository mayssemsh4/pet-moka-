package com.petconnect.notification.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares all exchanges, queues, and bindings for PetConnect.
 *
 * Exchange: petconnect.exchange (topic exchange)
 *
 * Queues and routing keys:
 *   user.registered              → user.registered
 *   signalement.created          → signalement.created
 *   adoption.request.submitted   → adoption.request.submitted
 *   adoption.request.approved    → adoption.request.approved
 *   adoption.request.rejected    → adoption.request.rejected
 */
@Configuration
public class RabbitMQConfig {

    // ── Exchange ──────────────────────────────────────────────────────────
    public static final String EXCHANGE = "petconnect.exchange";

    // ── Routing keys ──────────────────────────────────────────────────────
    public static final String USER_REGISTERED_KEY            = "user.registered";
    public static final String SIGNALEMENT_CREATED_KEY        = "signalement.created";
    public static final String ADOPTION_SUBMITTED_KEY         = "adoption.request.submitted";
    public static final String ADOPTION_APPROVED_KEY          = "adoption.request.approved";
    public static final String ADOPTION_REJECTED_KEY          = "adoption.request.rejected";

    // ── Queue names ───────────────────────────────────────────────────────
    public static final String USER_REGISTERED_QUEUE            = "user.registered";
    public static final String SIGNALEMENT_CREATED_QUEUE        = "signalement.created";
    public static final String ADOPTION_SUBMITTED_QUEUE         = "adoption.request.submitted";
    public static final String ADOPTION_APPROVED_QUEUE          = "adoption.request.approved";
    public static final String ADOPTION_REJECTED_QUEUE          = "adoption.request.rejected";

    // ── Exchange bean ─────────────────────────────────────────────────────
    @Bean
    public TopicExchange petconnectExchange() {
        return new TopicExchange(EXCHANGE);
    }

    // ── Queue beans ───────────────────────────────────────────────────────
    @Bean public Queue userRegisteredQueue()       { return new Queue(USER_REGISTERED_QUEUE,      true); }
    @Bean public Queue signalementCreatedQueue()   { return new Queue(SIGNALEMENT_CREATED_QUEUE,  true); }
    @Bean public Queue adoptionSubmittedQueue()    { return new Queue(ADOPTION_SUBMITTED_QUEUE,   true); }
    @Bean public Queue adoptionApprovedQueue()     { return new Queue(ADOPTION_APPROVED_QUEUE,    true); }
    @Bean public Queue adoptionRejectedQueue()     { return new Queue(ADOPTION_REJECTED_QUEUE,    true); }

    // ── Bindings — connect each queue to the exchange via its routing key ─
    @Bean
    public Binding userRegisteredBinding() {
        return BindingBuilder.bind(userRegisteredQueue())
                .to(petconnectExchange()).with(USER_REGISTERED_KEY);
    }

    @Bean
    public Binding signalementCreatedBinding() {
        return BindingBuilder.bind(signalementCreatedQueue())
                .to(petconnectExchange()).with(SIGNALEMENT_CREATED_KEY);
    }

    @Bean
    public Binding adoptionSubmittedBinding() {
        return BindingBuilder.bind(adoptionSubmittedQueue())
                .to(petconnectExchange()).with(ADOPTION_SUBMITTED_KEY);
    }

    @Bean
    public Binding adoptionApprovedBinding() {
        return BindingBuilder.bind(adoptionApprovedQueue())
                .to(petconnectExchange()).with(ADOPTION_APPROVED_KEY);
    }

    @Bean
    public Binding adoptionRejectedBinding() {
        return BindingBuilder.bind(adoptionRejectedQueue())
                .to(petconnectExchange()).with(ADOPTION_REJECTED_KEY);
    }

    // ── JSON message converter ────────────────────────────────────────────
    // Serializes/deserializes messages as JSON instead of Java bytes
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
