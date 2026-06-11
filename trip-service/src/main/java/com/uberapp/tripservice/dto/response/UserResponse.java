package com.uberapp.tripservice.dto.response;

import lombok.Data;

import java.util.UUID;

/**
 * Slim DTO for deserializing User Service responses in inter-service calls.
 * Only includes fields needed by the Trip Service.
 */
@Data
public class UserResponse {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String role;
}
