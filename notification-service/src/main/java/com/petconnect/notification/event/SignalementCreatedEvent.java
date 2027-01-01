package com.petconnect.notification.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Published by lost-and-found-service when a new report is created.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignalementCreatedEvent implements Serializable {
    private Long   signalementId;
    private String reporterEmail;
    private String reporterFirstName;
    private String type;     // LOST or FOUND
    private String espece;   // animal species
}
