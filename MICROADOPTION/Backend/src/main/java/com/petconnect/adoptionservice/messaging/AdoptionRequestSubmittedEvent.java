package com.petconnect.adoptionservice.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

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
