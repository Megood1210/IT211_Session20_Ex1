package com.bai1.controller;

import com.bai1.dto.LoginRequest;
import com.bai1.dto.LoginResponse;
import com.bai1.dto.RefreshRequest;
import com.bai1.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(@RequestBody RefreshRequest request) {
        return authService.refreshToken(request);
    }

    @PostMapping("/logout")
    public String logout(Authentication authentication) {
        authService.logout(authentication.getName());

        return "Logout success";
    }
}