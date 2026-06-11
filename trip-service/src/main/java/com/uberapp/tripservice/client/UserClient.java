package com.uberapp.tripservice.client;

import com.uberapp.tripservice.dto.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign client for calling User Service internal endpoints.
 * The base URL is configured in application.yml under services.user-service.url.
 *
 * fallbackFactory: provides a fallback implementation when the circuit is OPEN
 * or when Feign receives a non-2xx response. The factory receives the Throwable
 * so we can log the specific failure before returning the fallback response.
 *
 * NOTE: In production, internal endpoints should be protected with
 * service-to-service authentication (e.g., mTLS or a shared API key).
 */
@FeignClient(
        name = "user-service",
        url = "${services.user-service.url}",
        fallbackFactory = UserClientFallbackFactory.class
)
public interface UserClient {

    @GetMapping("/api/v1/internal/users/{id}")
    UserResponse getUserById(@PathVariable UUID id);
}
