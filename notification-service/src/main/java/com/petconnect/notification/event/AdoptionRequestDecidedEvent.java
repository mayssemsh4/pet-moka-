package com.petconnect.notification.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Published by adoption-service when a shelter approves or rejects a request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdoptionRequestDecidedEvent implements Serializable {
    private Long   requestId;
    private String petName;
    private String applicantEmail;
    private String applicantFirstName;
    private String decision;   // APPROVED or REJECTED
}
