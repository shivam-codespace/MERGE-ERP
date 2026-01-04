package com.mergeerp.transportservice.service;

import com.mergeerp.transportservice.dto.request.VehicleRequest;
import com.mergeerp.transportservice.dto.response.VehicleResponse;
import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.enums.VehicleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Vehicle Service Interface
 * Business logic for vehicle management
 */
public interface VehicleService {
    
    VehicleResponse addVehicle(VehicleRequest request, UUID userId);
    
    VehicleResponse updateVehicle(UUID id, VehicleRequest request, UUID userId);
    
    VehicleResponse getVehicleById(UUID id);
    
    Page<VehicleResponse> listVehicles(UUID schoolId, TransportStatus status, VehicleType vehicleType, Pageable pageable);
    
    void deactivateVehicle(UUID id, UUID userId);
}
