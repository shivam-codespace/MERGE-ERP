package com.mergeerp.authservice.service;

import com.mergeerp.authservice.dto.request.LoginRequest;
import com.mergeerp.authservice.dto.request.RegisterRequest;
import com.mergeerp.authservice.dto.request.TokenRefreshRequest;
import com.mergeerp.authservice.dto.response.AuthResponse;
import com.mergeerp.authservice.dto.response.MeResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(TokenRefreshRequest request);
    void logout(String refreshToken);
    MeResponse getCurrentUser(String email);
}
