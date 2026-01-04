package com.mergeerp.transportservice.dto.request;

import com.mergeerp.transportservice.enums.VehicleType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Vehicle Request DTO
 * Used for creating and updating vehicles
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotBlank(message = "Registration number is required")
    @Pattern(regexp = "^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$", 
             message = "Invalid registration number format (e.g., MH12AB1234)")
    private String registrationNumber;
    
    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;
    
    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 100, message = "Capacity cannot exceed 100")
    private Integer capacity;
    
    @NotBlank(message = "Driver name is required")
    @Size(min = 2, max = 100, message = "Driver name must be between 2 and 100 characters")
    private String driverName;
    
    @NotBlank(message = "Driver contact is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Driver contact must be 10 digits")
    private String driverContact;
}
