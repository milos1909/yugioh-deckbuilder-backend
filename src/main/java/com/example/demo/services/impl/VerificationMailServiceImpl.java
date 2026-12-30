package com.example.demo.services.impl;

import com.example.demo.services.VerificationMailService;

import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VerificationMailServiceImpl implements VerificationMailService {
    private final JavaMailSender sender;
    private final MailProperties mail;

    @Override
    public void send(String email, String username, int code) {
        if (!StringUtils.hasText(mail.getUsername()) || !StringUtils.hasText(mail.getPassword())) {
            throw new MailAuthenticationException("Missing SMTP credentials");
        }

        var message = new SimpleMailMessage();
        message.setFrom(mail.getUsername());
        message.setTo(email);
        message.setSubject("Email verification code");
        message.setText("""
                Hi %s, welcome to Yu-Gi-Oh! Deck Builder!

                Your verification code is %d.
                """.formatted(username, code));
        sender.send(message);
    }
}
