package com.uberapp.tripservice.client;

import com.uberapp.tripservice.dto.response.UserResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Feign FallbackFactory for UserClient.
 *
 * A FallbackFactory (vs plain Fallback) gives us access to the root cause Throwable,
 * which lets us log the specific failure reason before returning the fallback response.
 *
 * This acts as the FIRST line of defense at the Feign layer. The @CircuitBreaker
 * in UserVerificationService is the SECOND layer — it tracks failure rates and
 * eventually stops calling user-service entirely when it's consistently down.
 */
@Slf4j
@Component
public class UserClientFallbackFactory implements FallbackFactory<UserClient> {

    @Override
    public UserClient create(Throwable cause) {
        return new UserClient() {
            @Override
            public UserResponse getUserById(UUID id) {
                log.error("UserClient fallback triggered for userId={}. Cause: {} — {}",
                        id, cause.getClass().getSimpleName(), cause.getMessage());
                // Return null — UserVerificationService interprets null as "service unavailable"
                return null;
            }
        };
    }
}
