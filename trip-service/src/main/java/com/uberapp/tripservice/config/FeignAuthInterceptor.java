package com.uberapp.tripservice.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign RequestInterceptor — propagates the JWT from the incoming HTTP request
 * to all outgoing Feign calls made by this service.
 *
 * Why: When trip-service calls user-service, we want user-service to know
 * WHO is making the call. Even though the internal endpoint is currently
 * unauthenticated, this interceptor establishes the pattern for future phases
 * where service-to-service auth will be tightened.
 *
 * How it works:
 *   1. A rider's request arrives at trip-service with "Authorization: Bearer <token>"
 *   2. This interceptor copies that header onto the Feign request to user-service
 *   3. user-service receives the same JWT (it was issued for the user, not trip-service)
 *
 * Note: RequestContextHolder is thread-local. This works for synchronous servlet
 * requests but NOT for async threads. For async, propagate the token explicitly.
 */
@Slf4j
@Component
public class FeignAuthInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            // Called outside a servlet request context (e.g., scheduled task) — skip
            return;
        }

        String authHeader = attributes.getRequest().getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            template.header("Authorization", authHeader);
        }
    }
}
