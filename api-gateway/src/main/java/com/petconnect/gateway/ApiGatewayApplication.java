package com.petconnect.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the PetConnect API Gateway.
 *
 * <p>This service is the single entry point for the Angular frontend.
 * It routes incoming requests to:
 * <ul>
 *   <li>user-service      – port 8081 (auth, user profile, admin)</li>
 *   <li>lost-and-found-service – port 8082 (signalements, photos)</li>
 *   <li>adoption-service  – port 8083 (pets, adoption requests)</li>
 * </ul>
 *
 * <p>JWT validation is intentionally left to each downstream service.
 * The gateway only forwards the Authorization header transparently — it
 * does not re-validate or strip tokens, preserving the existing
 * per-service security model.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
