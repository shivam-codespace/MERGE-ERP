package com.mergeerp.parentservice.client;

import com.mergeerp.parentservice.dto.CreateUserRequest;
import com.mergeerp.parentservice.dto.UpdateUserRequest;
import com.mergeerp.parentservice.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Feign client for Auth-Service integration
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@FeignClient(name = "auth-service", url = "${auth.service.url:http://localhost:9070}")
public interface AuthServiceClient {
    
    /**
     * Create a new user account in Auth-Service
     */
    @PostMapping("/api/users")
    UserResponse createUser(@RequestBody CreateUserRequest request);
    
    /**
     * Update an existing user account in Auth-Service
     */
    @PutMapping("/api/users/{userId}")
    UserResponse updateUser(@PathVariable("userId") UUID userId, @RequestBody UpdateUserRequest request);
    
    /**
     * Disable a user account in Auth-Service
     */
    @PutMapping("/api/users/{userId}/disable")
    void disableUser(@PathVariable("userId") UUID userId);
    
    /**
     * Enable a user account in Auth-Service
     */
    @PutMapping("/api/users/{userId}/enable")
    void enableUser(@PathVariable("userId") UUID userId);
    
    /**
     * Get user details from Auth-Service
     */
    @GetMapping("/api/users/{userId}")
    UserResponse getUser(@PathVariable("userId") UUID userId);
}
