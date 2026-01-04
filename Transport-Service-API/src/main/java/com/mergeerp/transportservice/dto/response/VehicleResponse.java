package com.mergeerp.transportservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Vehicle Response DTO
 * Used for returning vehicle data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponse {
    
    private UUID id;
    private UUID schoolId;
    private String registrationNumber;
    private String vehicleType;
    private Integer capacity;
    private String driverName;
    private String driverContact;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
