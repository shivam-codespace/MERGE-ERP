package com.mergeerp.transportservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Student Transport Assignment Response DTO
 * Used for returning assignment data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTransportAssignmentResponse {
    
    private UUID id;
    private UUID studentId;
    private UUID routeId;
    private String pickUpPoint;
    private String dropPoint;
    private LocalDateTime assignedAt;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
