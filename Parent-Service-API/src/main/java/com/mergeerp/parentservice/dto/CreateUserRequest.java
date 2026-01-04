package com.mergeerp.parentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for creating a user in Auth-Service
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {
    
    private UUID schoolId;
    private String username;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String role; // "PARENT"
    private Boolean enabled;
}
