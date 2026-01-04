package com.mergeerp.transportservice.controller;

import com.mergeerp.transportservice.dto.request.VehicleRequest;
import com.mergeerp.transportservice.dto.response.ApiResponse;
import com.mergeerp.transportservice.dto.response.VehicleResponse;
import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.enums.VehicleType;
import com.mergeerp.transportservice.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Vehicle Controller
 * REST API endpoints for vehicle management
 */
@RestController
@RequestMapping("/transport/vehicles")
@RequiredArgsConstructor
@Tag(name = "Vehicle Management", description = "APIs for managing transport vehicles")
@SecurityRequirement(name = "bearerAuth")
public class VehicleController {
    
    private final VehicleService vehicleService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Add new vehicle", description = "Create a new transport vehicle")
    public ResponseEntity<ApiResponse<VehicleResponse>> addVehicle(
            @Valid @RequestBody VehicleRequest request,
            @RequestAttribute("userId") UUID userId) {
        
        VehicleResponse vehicle = vehicleService.addVehicle(request, userId);
        return new ResponseEntity<>(
                ApiResponse.success("Vehicle added successfully", vehicle),
                HttpStatus.CREATED
        );
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Update vehicle", description = "Update existing vehicle details")
    public ResponseEntity<ApiResponse<VehicleResponse>> updateVehicle(
            @PathVariable UUID id,
            @Valid @RequestBody VehicleRequest request,
            @RequestAttribute("userId") UUID userId) {
        
        VehicleResponse vehicle = vehicleService.updateVehicle(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success("Vehicle updated successfully", vehicle));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TRANSPORT_MANAGER')")
    @Operation(summary = "Get vehicle by ID", description = "Retrieve vehicle details by ID")
    public ResponseEntity<ApiResponse<VehicleResponse>> getVehicleById(@PathVariable UUID id) {
        VehicleResponse vehicle = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(ApiResponse.success("Vehicle retrieved successfully", vehicle));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TRANSPORT_MANAGER')")
    @Operation(summary = "List vehicles", description = "Get paginated list of vehicles with filters")
    public ResponseEntity<ApiResponse<Page<VehicleResponse>>> listVehicles(
            @RequestParam(required = false) UUID schoolId,
            @RequestParam(required = false) TransportStatus status,
            @RequestParam(required = false) VehicleType vehicleType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<VehicleResponse> vehicles = vehicleService.listVehicles(schoolId, status, vehicleType, pageable);
        return ResponseEntity.ok(ApiResponse.success("Vehicles retrieved successfully", vehicles));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Deactivate vehicle", description = "Deactivate a vehicle (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deactivateVehicle(
            @PathVariable UUID id,
            @RequestAttribute("userId") UUID userId) {
        
        vehicleService.deactivateVehicle(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Vehicle deactivated successfully", null));
    }
}
