package com.mergeerp.transportservice.service;

import com.mergeerp.transportservice.dto.request.VehicleRequest;
import com.mergeerp.transportservice.dto.response.VehicleResponse;
import com.mergeerp.transportservice.entity.Vehicle;
import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.enums.VehicleType;
import com.mergeerp.transportservice.exception.VehicleNotFoundException;
import com.mergeerp.transportservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Vehicle Service Implementation
 * Implements business logic for vehicle management
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {
    
    private final VehicleRepository vehicleRepository;
    
    @Override
    @Transactional
    public VehicleResponse addVehicle(VehicleRequest request, UUID userId) {
        log.info("Adding new vehicle with registration: {}", request.getRegistrationNumber());
        
        // Check if registration number already exists
        if (vehicleRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new IllegalArgumentException("Vehicle with registration number " + 
                request.getRegistrationNumber() + " already exists");
        }
        
        Vehicle vehicle = Vehicle.builder()
                .schoolId(request.getSchoolId())
                .registrationNumber(request.getRegistrationNumber())
                .vehicleType(request.getVehicleType())
                .capacity(request.getCapacity())
                .driverName(request.getDriverName())
                .driverContact(request.getDriverContact())
                .status(TransportStatus.ACTIVE)
                .build();
        
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle added successfully with ID: {}", savedVehicle.getId());
        
        return mapToResponse(savedVehicle);
    }
    
    @Override
    @Transactional
    public VehicleResponse updateVehicle(UUID id, VehicleRequest request, UUID userId) {
        log.info("Updating vehicle with ID: {}", id);
        
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + id));
        
        // Check if registration number is being changed and if it already exists
        if (!vehicle.getRegistrationNumber().equals(request.getRegistrationNumber()) &&
            vehicleRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new IllegalArgumentException("Vehicle with registration number " + 
                request.getRegistrationNumber() + " already exists");
        }
        
        vehicle.setRegistrationNumber(request.getRegistrationNumber());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setCapacity(request.getCapacity());
        vehicle.setDriverName(request.getDriverName());
        vehicle.setDriverContact(request.getDriverContact());
        
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle updated successfully");
        
        return mapToResponse(updatedVehicle);
    }
    
    @Override
    public VehicleResponse getVehicleById(UUID id) {
        log.info("Fetching vehicle with ID: {}", id);
        
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + id));
        
        return mapToResponse(vehicle);
    }
    
    @Override
    public Page<VehicleResponse> listVehicles(UUID schoolId, TransportStatus status, 
                                               VehicleType vehicleType, Pageable pageable) {
        log.info("Listing vehicles - schoolId: {}, status: {}, type: {}", schoolId, status, vehicleType);
        
        Page<Vehicle> vehicles = vehicleRepository.searchVehicles(schoolId, status, vehicleType, pageable);
        
        return vehicles.map(this::mapToResponse);
    }
    
    @Override
    @Transactional
    public void deactivateVehicle(UUID id, UUID userId) {
        log.info("Deactivating vehicle with ID: {}", id);
        
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + id));
        
        vehicle.setStatus(TransportStatus.INACTIVE);
        vehicleRepository.save(vehicle);
        
        log.info("Vehicle deactivated successfully");
    }
    
    private VehicleResponse mapToResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .schoolId(vehicle.getSchoolId())
                .registrationNumber(vehicle.getRegistrationNumber())
                .vehicleType(vehicle.getVehicleType().name())
                .capacity(vehicle.getCapacity())
                .driverName(vehicle.getDriverName())
                .driverContact(vehicle.getDriverContact())
                .status(vehicle.getStatus().name())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}
