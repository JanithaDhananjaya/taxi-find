package com.uberapp.apigateway.filter;

import com.uberapp.apigateway.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Global JWT filter — runs BEFORE every route.
 *
 * Flow:
 *  1. Skip validation for public paths (/api/v1/auth/**)
 *  2. Require "Authorization: Bearer <token>" header for all other paths
 *  3. Validate token signature and expiry using the same secret as user-service
 *  4. If valid → forward request downstream unchanged
 *  5. If invalid / missing → short-circuit with 401 (never reaches the service)
 *
 * NOTE: This is reactive (WebFlux). Use ServerWebExchange, NOT HttpServletRequest.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    // Paths that bypass JWT validation — must be accessible without a token
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/v1/auth/login",
            "/api/v1/auth/register"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Allow public endpoints through without a token
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or malformed Authorization header for path: {}", path);
            return rejectWithUnauthorized(exchange, "Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);

        try {
            // validateToken throws if the token is expired, tampered, or malformed
            jwtUtil.validateToken(token);
        } catch (Exception e) {
            log.warn("JWT validation failed for path {}: {}", path, e.getMessage());
            return rejectWithUnauthorized(exchange, "Invalid or expired JWT token");
        }

        // Token is valid — forward the original request (including the Authorization header)
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // Negative order means this filter runs before routing filters
        return -1;
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    /**
     * Short-circuits the request with a 401 JSON response.
     * Returns a Mono<Void> that writes the response and completes.
     */
    private Mono<Void> rejectWithUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

        String body = String.format(
                "{\"status\": 401, \"error\": \"Unauthorized\", \"message\": \"%s\"}", message
        );
        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));

        return response.writeWith(Mono.just(buffer));
    }
}
