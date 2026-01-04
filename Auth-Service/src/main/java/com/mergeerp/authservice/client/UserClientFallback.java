package com.mergeerp.authservice.client;

import com.mergeerp.authservice.client.dto.UserResponse;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UserClientFallback implements UserClient {
    
    @Override
    public UserResponse getByEmail(String email) {
        log.warn("User service is unavailable. Returning fallback response for email: {}", email);
        return UserResponse.builder()
                .email(email)
                .available(false)
                .build();
    }
}
