package com.petconnect.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares every route the gateway handles.
 *
 * <p>Service addresses and ports are taken directly from the downstream
 * application.yml files:
 * <ul>
 *   <li>user-service      → localhost:8081  (spring.application.name: user-service)</li>
 *   <li>lost-and-found-service → localhost:8082  (spring.application.name: lost-and-found-service)</li>
 *   <li>adoption-service  → localhost:8083  (spring.application.name: adoption-service)</li>
 * </ul>
 *
 * <p><strong>No path rewriting.</strong> Every service uses its own prefixes
 * (/api/auth, /api/users, /api/admin, /api/signalements, /api/photos,
 * /api/pets, /api/adoption-requests) so the gateway simply forwards the
 * full path as-is.  Rewriting would break the downstream controllers.
 *
 * <p><strong>Authorization header forwarding.</strong> Spring Cloud Gateway
 * passes all incoming request headers to the downstream service by default.
 * No explicit "add header" filter is needed; the Bearer token the Angular
 * interceptor attaches arrives at each service unchanged.
 *
 * <p><strong>Route ordering.</strong> More specific paths come before broader
 * ones so that prefix matching is unambiguous.
 */
@Configuration
public class GatewayRoutesConfig {

    // ── Downstream service base URLs ──────────────────────────────────────
    // lb:// tells the gateway to resolve the address through Eureka and
    // load-balance across all healthy instances of that service.

    private static final String USER_SERVICE_URL       = "lb://user-service";
    private static final String LOST_FOUND_SERVICE_URL = "lb://lost-and-found-service";
    private static final String ADOPTION_SERVICE_URL   = "lb://adoption-service";

    @Bean
    public RouteLocator petConnectRoutes(RouteLocatorBuilder builder) {
        return builder.routes()

                // ── User Service (port 8081) ───────────────────────────────

                /*
                 * Authentication – PUBLIC (no JWT required by the User Service).
                 * POST /api/auth/register
                 * POST /api/auth/login
                 */
                .route("user-service-auth", r -> r
                        .path("/api/auth/**")
                        .uri(USER_SERVICE_URL))

                /*
                 * Admin endpoints – require ADMIN role (enforced by user-service).
                 * GET    /api/admin/users
                 * PATCH  /api/admin/users/{id}/role
                 * PATCH  /api/admin/users/{id}/status
                 * DELETE /api/admin/users/{id}
                 */
                .route("user-service-admin", r -> r
                        .path("/api/admin/**")
                        .uri(USER_SERVICE_URL))

                /*
                 * User profile endpoints – require a valid JWT (enforced by user-service).
                 * GET  /api/users/me
                 * PUT  /api/users/me
                 * GET  /api/users/{id}
                 */
                .route("user-service-users", r -> r
                        .path("/api/users/**")
                        .uri(USER_SERVICE_URL))

                // ── Lost-and-Found Service (port 8082) ────────────────────

                /*
                 * Photo endpoints – mixed access:
                 *   GET    /api/signalements/{id}/photos  → public
                 *   POST   /api/signalements/{id}/photos  → requires JWT
                 *   DELETE /api/photos/{photoId}          → requires JWT
                 *
                 * This route covers both /api/signalements/{id}/photos and
                 * /api/photos/{photoId} via a combined predicate.
                 */
                .route("lost-found-photos", r -> r
                        .path("/api/photos/**")
                        .uri(LOST_FOUND_SERVICE_URL))

                /*
                 * Signalement (report) endpoints – mixed access:
                 *   GET   /api/signalements            → public (list with filters)
                 *   GET   /api/signalements/{id}        → public
                 *   POST  /api/signalements             → requires JWT
                 *   PUT   /api/signalements/{id}        → requires JWT
                 *   PATCH /api/signalements/{id}/close  → requires JWT
                 *   GET   /api/signalements/mes-signalements → requires JWT
                 *   POST  /api/signalements/{id}/photos → requires JWT
                 *   GET   /api/signalements/{id}/photos → public
                 *
                 * The lost-and-found SecurityConfig enforces these rules itself.
                 */
                .route("lost-found-signalements", r -> r
                        .path("/api/signalements/**")
                        .uri(LOST_FOUND_SERVICE_URL))

                /*
                 * Static uploaded photos served by the lost-and-found service.
                 * GET /uploads/**
                 */
                .route("lost-found-uploads", r -> r
                        .path("/uploads/**")
                        .uri(LOST_FOUND_SERVICE_URL))

                // ── Adoption Service (port 8083) ──────────────────────────

                /*
                 * Pet listing images – PUBLIC per adoption SecurityConfig.
                 * GET /api/pets/images/{filename}
                 *
                 * Must come before the broader /api/pets/** route to avoid
                 * the image path being swallowed by a less specific rule.
                 */
                .route("adoption-pet-images", r -> r
                        .path("/api/pets/images/**")
                        .uri(ADOPTION_SERVICE_URL))

                /*
                 * Pet endpoints – require JWT (except /api/pets/images/**):
                 *   GET    /api/pets              → authenticated
                 *   GET    /api/pets/{id}         → authenticated
                 *   GET    /api/pets/my           → SHELTER role
                 *   POST   /api/pets              → SHELTER role (multipart)
                 *   PUT    /api/pets/{id}         → SHELTER role (multipart)
                 *   DELETE /api/pets/{id}         → SHELTER or ADMIN
                 */
                .route("adoption-pets", r -> r
                        .path("/api/pets/**")
                        .uri(ADOPTION_SERVICE_URL))

                /*
                 * Adoption request endpoints – require JWT:
                 *   POST   /api/adoption-requests           → USER/VETERINARIAN
                 *   GET    /api/adoption-requests/my        → USER/VETERINARIAN
                 *   GET    /api/adoption-requests/pet/{id}  → SHELTER/ADMIN
                 *   GET    /api/adoption-requests/{id}      → authenticated
                 *   PATCH  /api/adoption-requests/{id}/approve → SHELTER
                 *   PATCH  /api/adoption-requests/{id}/reject  → SHELTER
                 *   DELETE /api/adoption-requests/{id}      → authenticated
                 */
                .route("adoption-requests", r -> r
                        .path("/api/adoption-requests/**")
                        .uri(ADOPTION_SERVICE_URL))

                .build();
    }
}
