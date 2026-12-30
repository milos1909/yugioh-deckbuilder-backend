package com.example.demo.mappers;

import com.example.demo.entities.User;
import com.example.demo.dto.auth.RegisterRequest;
import com.example.demo.dto.auth.RegisterResponse;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserMapper {

    public static User toEntity(RegisterRequest request, PasswordEncoder passwordEncoder) {
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        return user;
    }

    public static RegisterResponse toRegisterResponse(User user, boolean emailVerificationRequired) {
        return new RegisterResponse(user.getId(), emailVerificationRequired, user.getUsername(), user.getEmail());
    }
}
