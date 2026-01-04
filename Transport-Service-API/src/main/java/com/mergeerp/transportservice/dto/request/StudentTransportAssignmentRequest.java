package com.mergeerp.transportservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Student Transport Assignment Request DTO
 * Used for assigning students to routes
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTransportAssignmentRequest {
    
    @NotNull(message = "Student ID is required")
    private UUID studentId;
    
    @NotNull(message = "Route ID is required")
    private UUID routeId;
    
    @NotBlank(message = "Pick-up point is required")
    private String pickUpPoint;
    
    @NotBlank(message = "Drop point is required")
    private String dropPoint;
}
