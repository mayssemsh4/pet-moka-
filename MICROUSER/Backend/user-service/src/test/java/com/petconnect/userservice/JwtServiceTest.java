package com.petconnect.userservice;

import com.petconnect.userservice.security.JwtProperties;
import com.petconnect.userservice.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret("test-only-dummy-value-not-a-real-secret-0123456789");
        props.setExpirationMs(86_400_000L);
        jwtService = new JwtService(props);
    }

    @Test
    void generatedToken_isValid() {
        String token = jwtService.generateToken(1L, "alice@example.com", "USER");
        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    void extractEmail_returnsCorrectEmail() {
        String token = jwtService.generateToken(1L, "alice@example.com", "USER");
        assertThat(jwtService.extractEmail(token)).isEqualTo("alice@example.com");
    }

    @Test
    void extractUserId_returnsCorrectId() {
        String token = jwtService.generateToken(42L, "bob@example.com", "ADMIN");
        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
    }

    @Test
    void extractRole_returnsCorrectRole() {
        String token = jwtService.generateToken(1L, "vet@example.com", "VETERINARIAN");
        assertThat(jwtService.extractRole(token)).isEqualTo("VETERINARIAN");
    }

    @Test
    void tamperedToken_isInvalid() {
        String token = jwtService.generateToken(1L, "alice@example.com", "USER");
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";
        assertThat(jwtService.isTokenValid(tampered)).isFalse();
    }

    @Test
    void randomString_isInvalid() {
        assertThat(jwtService.isTokenValid("not.a.jwt")).isFalse();
    }
}
