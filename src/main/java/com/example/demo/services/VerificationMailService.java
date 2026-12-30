package com.example.demo.services;

public interface VerificationMailService {
    void send(String email, String username, int code);
}
