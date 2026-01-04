package com.mergeerp.parentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating a user in Auth-Service
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserRequest {
    
    private String email;
    private String firstName;
    private String lastName;
    private Boolean enabled;
}
