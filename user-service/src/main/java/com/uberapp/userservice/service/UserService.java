package com.uberapp.userservice.service;

import com.uberapp.userservice.dto.request.LoginRequest;
import com.uberapp.userservice.dto.request.RegisterRequest;
import com.uberapp.userservice.dto.response.AuthResponse;
import com.uberapp.userservice.dto.response.UserResponse;

import java.util.UUID;

public interface UserService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserResponse getUserById(UUID id);
    UserResponse getCurrentUser(String email);
}
