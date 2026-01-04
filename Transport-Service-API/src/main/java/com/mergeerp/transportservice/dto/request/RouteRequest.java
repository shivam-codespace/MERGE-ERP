package com.mergeerp.transportservice.dto.request;

import com.mergeerp.transportservice.model.DropPoint;
import com.mergeerp.transportservice.model.PickUpPoint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Route Request DTO
 * Used for creating and updating routes
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotBlank(message = "Route name is required")
    private String routeName;
    
    @NotNull(message = "Vehicle ID is required")
    private UUID vehicleId;
    
    @NotBlank(message = "Start location is required")
    private String startLocation;
    
    @NotBlank(message = "End location is required")
    private String endLocation;
    
    @NotEmpty(message = "Pick-up points are required")
    private List<PickUpPoint> pickUpPoints;
    
    @NotEmpty(message = "Drop points are required")
    private List<DropPoint> dropPoints;
}
