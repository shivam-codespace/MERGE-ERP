package com.mergeerp.transportservice.dto.response;

import com.mergeerp.transportservice.model.DropPoint;
import com.mergeerp.transportservice.model.PickUpPoint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Route Response DTO
 * Used for returning route data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteResponse {
    
    private UUID id;
    private UUID schoolId;
    private String routeName;
    private UUID vehicleId;
    private String startLocation;
    private String endLocation;
    private List<PickUpPoint> pickUpPoints;
    private List<DropPoint> dropPoints;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
