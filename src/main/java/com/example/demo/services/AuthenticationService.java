package com.example.demo.services;

import com.example.demo.dto.auth.LoginResponse;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.RegisterRequest;
import com.example.demo.dto.auth.RegisterResponse;

public interface AuthenticationService {
    RegisterResponse signup(RegisterRequest request);

    void verifyEmail(int code);

    LoginResponse authenticate(LoginRequest request);
}
