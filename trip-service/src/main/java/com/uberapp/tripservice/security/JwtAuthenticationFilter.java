package com.uberapp.tripservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Servlet filter that validates incoming JWTs on every request.
 *
 * Unlike user-service, trip-service has no user database. Authentication
 * relies entirely on the JWT signature — if the signature is valid and the
 * token hasn't expired, we trust the embedded claims (userId, email, role).
 *
 * This provides "defense in depth": even if the API Gateway is bypassed,
 * trip-service independently rejects requests with invalid tokens.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        // Only authenticate if no existing auth in context (prevents double-processing)
        if (jwtUtil.isTokenValid(jwt) && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Extract all identity claims from the token — no DB call needed
            UUID userId = jwtUtil.extractUserId(jwt);
            String email = jwtUtil.extractUsername(jwt);
            String role  = jwtUtil.extractRole(jwt);

            JwtUserDetails userDetails = new JwtUserDetails(userId, email, role);

            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
            );
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);

        } else if (!jwtUtil.isTokenValid(jwt)) {
            log.warn("Rejected request with invalid JWT to path: {}", request.getRequestURI());
        }

        filterChain.doFilter(request, response);
    }
}
