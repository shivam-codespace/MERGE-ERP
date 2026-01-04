package com.mergeerp.transportservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * My Route Response DTO
 * Used for students/parents to view their assigned route
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MyRouteResponse {
    
    private UUID assignmentId;
    private String routeName;
    private String vehicleRegistration;
    private String vehicleType;
    private String driverName;
    private String driverContact;
    private String pickUpPoint;
    private String pickUpTime;
    private String dropPoint;
    private String dropTime;
    private String status;
}
