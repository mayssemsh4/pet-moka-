package com.petconnect.lostandfound.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignalementCreatedEvent implements Serializable {
    private Long   signalementId;
    private String reporterEmail;
    private String reporterFirstName;
    private String type;
    private String espece;
}
