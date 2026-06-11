package com.uberapp.tripservice.service;

import com.uberapp.tripservice.client.UserClient;
import com.uberapp.tripservice.dto.response.UserResponse;
import com.uberapp.tripservice.exception.UserServiceException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Isolated bean for calling user-service, so @CircuitBreaker AOP advice
 * can intercept it. Spring AOP works via proxy — an annotated private method
 * called from the same class would be bypassed (self-invocation problem).
 *
 * --- Circuit Breaker Behaviour ---
 *
 * CLOSED (normal):  calls go through to user-service
 * OPEN  (tripped):  calls are immediately sent to fallback without hitting user-service.
 *                   Circuit opens when the failure rate exceeds the configured threshold.
 * HALF-OPEN:        after waitDurationInOpenState, a few trial calls are allowed through.
 *                   If they succeed, circuit closes; if they fail, it stays open.
 *
 * The circuit breaker ignores UserServiceException so that 404 (rider-not-found)
 * business errors do not count as infrastructure failures.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserVerificationService {

    private final UserClient userClient;

    /**
     * Fetches user by id from user-service.
     *
     * Returns:
     *  - UserResponse  — user exists, service is healthy
     *  - null          — service is down or circuit is open (fallback path)
     *
     * Throws UserServiceException directly (not via fallback) when the user is
     * genuinely not found (HTTP 404). This exception is ignored by the circuit
     * breaker so it does not count toward the failure rate.
     */
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserFallback")
    public UserResponse getUser(UUID userId) {
        try {
            return userClient.getUserById(userId);
        } catch (FeignException.NotFound e) {
            // 404 is a business error — rider does not exist.
            // Throw directly so the circuit breaker ignores it (see ignoreExceptions in yml).
            throw new UserServiceException("Rider not found with id: " + userId);
        }
    }

    /**
     * Called when: the circuit is OPEN, OR any non-ignored exception escapes getUser().
     * (FeignException for 5xx, ConnectException for network down, etc.)
     *
     * Returns null to signal "service unavailable" to the caller.
     * The null check in TripServiceImpl converts this into a user-friendly error.
     */
    public UserResponse getUserFallback(UUID userId, Throwable throwable) {
        log.warn("Circuit breaker fallback activated. userId={}, cause={}: {}",
                userId, throwable.getClass().getSimpleName(), throwable.getMessage());
        return null;
    }
}
