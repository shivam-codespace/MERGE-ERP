package com.mergeerp.parentservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for unmapping a parent from a student
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnmapParentStudentRequest {
    
    /**
     * Student ID to unmap from parent (required)
     */
    @NotNull(message = "Student ID is required")
    private UUID studentId;
}
