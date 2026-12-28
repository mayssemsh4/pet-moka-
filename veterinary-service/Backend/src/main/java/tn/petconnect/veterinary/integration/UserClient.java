package tn.petconnect.veterinary.integration;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Contract read from the shared user-service UserController and UserResponse.
@FeignClient(name="user-service", configuration=UserClient.AuthConfig.class)
public interface UserClient {
    @GetMapping("/api/users/{id}")
    UserProfile byId(@PathVariable("id") Long id);

    @GetMapping("/api/users/me")
    UserProfile me();

    @JsonIgnoreProperties(ignoreUnknown=true)
    record UserProfile(Long id, String firstName, String lastName,
                       String email, String role, Boolean enabled) {}

    class AuthConfig {
        @org.springframework.context.annotation.Bean
        feign.RequestInterceptor forwardBearer() {
            return template -> {
                var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
                if(auth instanceof org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken jwt)
                    template.header("Authorization", "Bearer "+jwt.getToken().getTokenValue());
            };
        }
    }
}
