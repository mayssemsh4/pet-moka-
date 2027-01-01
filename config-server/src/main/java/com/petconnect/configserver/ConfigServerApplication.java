package com.petconnect.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * PetConnect – Centralized Configuration Server.
 *
 * Serves configuration to all microservices on startup.
 * Config files live in src/main/resources/config-repo/.
 * Each service fetches its config from http://localhost:8888.
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
