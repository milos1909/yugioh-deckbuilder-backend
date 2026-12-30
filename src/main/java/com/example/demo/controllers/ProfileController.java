package com.example.demo.controllers;

import com.example.demo.dto.user.UserProfileResponse;
import com.example.demo.entities.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProfileController {
    @GetMapping("/user/profile")
    public UserProfileResponse getProfile(@AuthenticationPrincipal User user) {
        return new UserProfileResponse(user.getId(), user.getUsername(), user.getEmail());
    }
}
