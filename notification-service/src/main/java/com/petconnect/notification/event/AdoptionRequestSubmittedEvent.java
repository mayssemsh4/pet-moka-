package com.petconnect.notification.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Published by adoption-service when a user submits an adoption request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdoptionRequestSubmittedEvent implements Serializable {
    private Long   requestId;
    private String petName;
    private String applicantEmail;
    private String applicantFirstName;
    private String shelterEmail;
}
