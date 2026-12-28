package com.petconnect.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Catches exceptions that propagate out of the gateway and returns a clean
 * JSON error body instead of an HTML stack trace.
 *
 * <p>Covered situations:
 * <ul>
 *   <li>Downstream service is unavailable (ConnectException → 503).</li>
 *   <li>No route matched the request path (404).</li>
 *   <li>Any other unhandled exception (500).</li>
 * </ul>
 *
 * <p>Sensitive details (exception messages that might leak internal addresses
 * or stack traces) are intentionally kept out of the response body; they are
 * written only to the application log at WARN or ERROR level.
 */
@Slf4j
@Order(-1)   // run before the default Spring Boot error handler
@Configuration
public class GatewayErrorHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        HttpStatus status;
        String     message;

        if (ex instanceof ResponseStatusException rse) {
            status  = HttpStatus.resolve(rse.getStatusCode().value());
            if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;
            message = rse.getReason() != null ? rse.getReason() : status.getReasonPhrase();
        } else if (isConnectionFailure(ex)) {
            status  = HttpStatus.SERVICE_UNAVAILABLE;
            message = "A downstream service is currently unavailable. Please try again later.";
            log.warn("Gateway – downstream connection failure for [{}]: {}",
                    exchange.getRequest().getPath(), ex.getMessage());
        } else {
            status  = HttpStatus.INTERNAL_SERVER_ERROR;
            message = "An unexpected gateway error occurred.";
            log.error("Gateway – unhandled exception for [{}]",
                    exchange.getRequest().getPath(), ex);
        }

        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String body = String.format(
                "{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
                status.value(),
                status.getReasonPhrase(),
                message,
                exchange.getRequest().getPath().value()
        );

        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    /**
     * Returns true when the root cause signals a network-level connection
     * problem to a downstream service (the service is down or unreachable).
     */
    private boolean isConnectionFailure(Throwable ex) {
        if (ex instanceof java.net.ConnectException)      return true;
        if (ex instanceof java.io.IOException)             return true;
        // Reactor Netty wraps connection errors in this type
        if (ex.getClass().getName().contains("ConnectException")) return true;
        Throwable cause = ex.getCause();
        return cause != null && isConnectionFailure(cause);
    }
}
