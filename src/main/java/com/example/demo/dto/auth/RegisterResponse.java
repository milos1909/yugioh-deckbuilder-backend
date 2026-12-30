package com.example.demo.dto.auth;

public record RegisterResponse(
        int id,
        boolean emailVerificationRequired,
        String username,
        String email
) {}
