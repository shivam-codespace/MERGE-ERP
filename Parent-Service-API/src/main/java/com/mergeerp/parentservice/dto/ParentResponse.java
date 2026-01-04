package com.mergeerp.parentservice.dto;

import com.mergeerp.parentservice.enums.ParentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for parent information
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentResponse {
    
    private UUID id;
    private UUID schoolId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gender;
    private String address;
    private ParentStatus status;
    private UUID userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
