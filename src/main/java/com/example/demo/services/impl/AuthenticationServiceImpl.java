package com.example.demo.services.impl;

import com.example.demo.services.AuthenticationService;
import com.example.demo.services.JwtService;
import com.example.demo.services.VerificationMailService;

import com.example.demo.exceptions.user.UserAlreadyExistException;
import com.example.demo.mappers.UserMapper;
import com.example.demo.dto.auth.LoginResponse;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.RegisterRequest;
import com.example.demo.dto.auth.RegisterResponse;
import com.example.demo.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

import java.security.SecureRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final VerificationMailService verificationMail;

    @Value("${app.email-verification.enabled:true}")
    private boolean emailVerificationEnabled;

    @Transactional
    @Override
    public RegisterResponse signup(RegisterRequest request) {
        checkAvailability(request);
        var user = UserMapper.toEntity(request, passwordEncoder);
        if (emailVerificationEnabled) {
            user.setEmailCode(generateVerificationCode());
        }

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // Another signup may have claimed the username or email since the first check.
            throw new UserAlreadyExistException("Username or email already registered.");
        }
        if (emailVerificationEnabled) {
            verificationMail.send(user.getEmail(), user.getUsername(), user.getEmailCode());
        }
        return UserMapper.toRegisterResponse(user, emailVerificationEnabled);
    }

    private int generateVerificationCode() {
        int code;
        do {
            code = RANDOM.nextInt(100_000, 1_000_000);
        } while (userRepository.existsByEmailCodeAndVerifiedAtIsNull(code));
        return code;
    }

    private void checkAvailability(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new UserAlreadyExistException("USERNAME_ALREADY_EXISTS");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistException("EMAIL_ALREADY_EXISTS");
        }
    }

    @Transactional
    @Override
    public void verifyEmail(int code) {
        // Roll back if the code matches more than one pending account.
        if (userRepository.verifyEmail(code) != 1) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "NOT_FOUND");
        }
    }

    @Override
    public LoginResponse authenticate(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        var authenticatedUser = userRepository.findByUsername(request.username());

        if (authenticatedUser == null){
            throw new UsernameNotFoundException("User " + request.username() + " not found");
        }
                
        String jwtToken = jwtService.generateToken(authenticatedUser);

        return new LoginResponse(jwtToken, authenticatedUser.getUsername(), jwtService.getExpirationTime());
    }
}
