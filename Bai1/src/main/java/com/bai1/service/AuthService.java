package com.bai1.service;

import com.bai1.dto.LoginRequest;
import com.bai1.dto.LoginResponse;
import com.bai1.dto.RefreshRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(RefreshRequest request);

    void logout(String username);
}