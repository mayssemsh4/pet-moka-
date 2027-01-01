package com.petconnect.lostandfound.service;

import com.petconnect.lostandfound.dto.*;
import com.petconnect.lostandfound.entity.Signalement;
import com.petconnect.lostandfound.entity.StatutSignalement;
import com.petconnect.lostandfound.exception.AccessDeniedException;
import com.petconnect.lostandfound.exception.SignalementNotFoundException;
import com.petconnect.lostandfound.messaging.RabbitMQConfig;
import com.petconnect.lostandfound.messaging.SignalementCreatedEvent;
import com.petconnect.lostandfound.repository.SignalementRepository;
import com.petconnect.lostandfound.security.JwtPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SignalementService {

    private final SignalementRepository signalementRepository;
    private final SignalementMapper     mapper;
    private final RabbitTemplate        rabbitTemplate;

    // ── Create ────────────────────────────────────────────────────────────

    public SignalementResponse create(CreateSignalementRequest req, JwtPrincipal principal) {
        Signalement s = Signalement.builder()
                .utilisateurId(principal.userId())
                .nomAnimal(req.getNomAnimal())
                .espece(req.getEspece())
                .description(req.getDescription())
                .type(req.getType())
                .contact(req.getContact())
                .statut(StatutSignalement.OPEN)
                .localisation(mapper.toLocalisation(req.getLocalisation()))
                .build();

        Signalement saved = signalementRepository.save(s);
        log.debug("Created signalement id={} for userId={}", saved.getId(), principal.userId());

        // Publish event — notification-service sends confirmation email
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.SIGNALEMENT_CREATED_KEY,
                    new SignalementCreatedEvent(
                            saved.getId(),
                            principal.email(),
                            principal.email(), // firstName not in JWT — use email as fallback
                            req.getType().name(),
                            req.getEspece()
                    )
            );
            log.info("Published signalement.created event for id={}", saved.getId());
        } catch (Exception e) {
            log.warn("Could not publish signalement.created event: {}", e.getMessage());
        }

        return mapper.toResponse(saved);
    }

    // ── Read ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<SignalementResponse> findAll(SignalementFilterRequest filter, Pageable pageable) {
        return signalementRepository
                .findAll(SignalementSpecification.from(filter), pageable)
                .map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SignalementResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<SignalementResponse> findByUser(Long userId, Pageable pageable) {
        return signalementRepository
                .findByUtilisateurId(userId, pageable)
                .map(mapper::toResponse);
    }

    // ── Update ────────────────────────────────────────────────────────────

    public SignalementResponse update(Long id, UpdateSignalementRequest req, Long currentUserId) {
        Signalement s = getOrThrow(id);
        assertOwner(s, currentUserId);

        if (req.getNomAnimal()   != null) s.setNomAnimal(req.getNomAnimal());
        if (req.getEspece()      != null) s.setEspece(req.getEspece());
        if (req.getDescription() != null) s.setDescription(req.getDescription());
        if (req.getType()        != null) s.setType(req.getType());
        if (req.getContact()     != null) s.setContact(req.getContact());

        if (req.getLocalisation() != null) {
            var loc = s.getLocalisation();
            if (loc == null) {
                s.setLocalisation(mapper.toLocalisation(req.getLocalisation()));
            } else {
                loc.setAdresse(req.getLocalisation().getAdresse());
                loc.setLatitude(req.getLocalisation().getLatitude());
                loc.setLongitude(req.getLocalisation().getLongitude());
            }
        }

        return mapper.toResponse(signalementRepository.save(s));
    }

    // ── Close ─────────────────────────────────────────────────────────────

    public SignalementResponse close(Long id, Long currentUserId) {
        Signalement s = getOrThrow(id);
        assertOwner(s, currentUserId);
        s.setStatut(StatutSignalement.CLOSED);
        return mapper.toResponse(signalementRepository.save(s));
    }

    // ── Internal helpers ──────────────────────────────────────────────────

    Signalement getOrThrow(Long id) {
        return signalementRepository.findById(id)
                .orElseThrow(() -> new SignalementNotFoundException(id));
    }

    private void assertOwner(Signalement s, Long currentUserId) {
        if (!s.getUtilisateurId().equals(currentUserId)) {
            throw new AccessDeniedException();
        }
    }
}
