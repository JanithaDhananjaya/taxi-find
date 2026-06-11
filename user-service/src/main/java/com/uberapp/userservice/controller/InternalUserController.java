package com.uberapp.userservice.controller;

import com.uberapp.userservice.dto.response.UserResponse;
import com.uberapp.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Unauthenticated endpoints for internal service-to-service calls only.
 *
 * These are permitted without a JWT in SecurityConfig. In production this path
 * should be protected by network policy, mTLS, or a shared service-account token.
 */
@RestController
@RequestMapping("/api/v1/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }
}
