package com.petconnect.eurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * PetConnect – Eureka Service Registry.
 *
 * <p>This application acts as the central service registry for all
 * PetConnect microservices. Every service registers itself here on
 * startup and the API Gateway queries this registry to discover
 * service locations by name instead of hardcoded URLs.
 *
 * <p>Dashboard available at: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
