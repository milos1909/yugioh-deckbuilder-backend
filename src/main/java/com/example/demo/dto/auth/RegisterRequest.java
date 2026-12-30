package com.example.demo.dto.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record RegisterRequest(
        @NotBlank(message = "MISSING_FIELDS")
        @Email(message = "INVALID_EMAIL")
        @Size(max = 255, message = "Email must be at most 255 characters.")
        String email,

        @NotBlank(message = "MISSING_FIELDS")
        @Size(max = 255, message = "Username must be at most 255 characters.")
        String username,

        @NotBlank(message = "MISSING_FIELDS")
        @Size(min = 8, message = "Password must be at least 8 characters.")
        String password
) {
    public RegisterRequest {
        username = username == null ? null : username.strip();
        email = email == null ? null : email.strip();
    }

    @AssertTrue(message = "Password must be at most 72 UTF-8 bytes.")
    public boolean isPasswordWithinBcryptLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    @Override
    public String toString() {
        return "RegisterRequest[credentials redacted]";
    }
}
