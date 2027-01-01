package com.petconnect.notification.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Published by user-service when a new user registers.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisteredEvent implements Serializable {
    private Long   userId;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
}
