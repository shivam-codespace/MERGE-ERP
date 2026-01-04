package com.mergeerp.transportservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mergeerp.transportservice.dto.request.RouteRequest;
import com.mergeerp.transportservice.dto.response.RouteResponse;
import com.mergeerp.transportservice.entity.Route;
import com.mergeerp.transportservice.entity.Vehicle;
import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.exception.RouteNotFoundException;
import com.mergeerp.transportservice.exception.VehicleNotFoundException;
import com.mergeerp.transportservice.model.DropPoint;
import com.mergeerp.transportservice.model.PickUpPoint;
import com.mergeerp.transportservice.repository.RouteRepository;
import com.mergeerp.transportservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Route Service Implementation
 * Implements business logic for route management
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RouteServiceImpl implements RouteService {
    
    private final RouteRepository routeRepository;
    private final VehicleRepository vehicleRepository;
    private final ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public RouteResponse createRoute(RouteRequest request, UUID userId) {
        log.info("Creating new route: {}", request.getRouteName());
        
        // Verify vehicle exists
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + request.getVehicleId()));
        
        // Verify vehicle belongs to the same school
        if (!vehicle.getSchoolId().equals(request.getSchoolId())) {
            throw new IllegalArgumentException("Vehicle does not belong to the specified school");
        }
        
        Route route = Route.builder()
                .schoolId(request.getSchoolId())
                .routeName(request.getRouteName())
                .vehicleId(request.getVehicleId())
                .startLocation(request.getStartLocation())
                .endLocation(request.getEndLocation())
                .pickUpPoints(serializePickUpPoints(request.getPickUpPoints()))
                .dropPoints(serializeDropPoints(request.getDropPoints()))
                .status(TransportStatus.ACTIVE)
                .build();
        
        Route savedRoute = routeRepository.save(route);
        log.info("Route created successfully with ID: {}", savedRoute.getId());
        
        return mapToResponse(savedRoute);
    }
    
    @Override
    @Transactional
    public RouteResponse updateRoute(UUID id, RouteRequest request, UUID userId) {
        log.info("Updating route with ID: {}", id);
        
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RouteNotFoundException("Route not found with ID: " + id));
        
        // Verify vehicle exists if being changed
        if (!route.getVehicleId().equals(request.getVehicleId())) {
            Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                    .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + request.getVehicleId()));
            
            if (!vehicle.getSchoolId().equals(request.getSchoolId())) {
                throw new IllegalArgumentException("Vehicle does not belong to the specified school");
            }
        }
        
        route.setRouteName(request.getRouteName());
        route.setVehicleId(request.getVehicleId());
        route.setStartLocation(request.getStartLocation());
        route.setEndLocation(request.getEndLocation());
        route.setPickUpPoints(serializePickUpPoints(request.getPickUpPoints()));
        route.setDropPoints(serializeDropPoints(request.getDropPoints()));
        
        Route updatedRoute = routeRepository.save(route);
        log.info("Route updated successfully");
        
        return mapToResponse(updatedRoute);
    }
    
    @Override
    public RouteResponse getRouteById(UUID id) {
        log.info("Fetching route with ID: {}", id);
        
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RouteNotFoundException("Route not found with ID: " + id));
        
        return mapToResponse(route);
    }
    
    @Override
    public Page<RouteResponse> listRoutes(UUID schoolId, UUID vehicleId, TransportStatus status, Pageable pageable) {
        log.info("Listing routes - schoolId: {}, vehicleId: {}, status: {}", schoolId, vehicleId, status);
        
        Page<Route> routes = routeRepository.searchRoutes(schoolId, vehicleId, status, pageable);
        
        return routes.map(this::mapToResponse);
    }
    
    @Override
    @Transactional
    public void deactivateRoute(UUID id, UUID userId) {
        log.info("Deactivating route with ID: {}", id);
        
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RouteNotFoundException("Route not found with ID: " + id));
        
        route.setStatus(TransportStatus.INACTIVE);
        routeRepository.save(route);
        
        log.info("Route deactivated successfully");
    }
    
    private String serializePickUpPoints(List<PickUpPoint> pickUpPoints) {
        try {
            return objectMapper.writeValueAsString(pickUpPoints);
        } catch (JsonProcessingException e) {
            log.error("Error serializing pick-up points", e);
            throw new IllegalArgumentException("Invalid pick-up points format");
        }
    }
    
    private String serializeDropPoints(List<DropPoint> dropPoints) {
        try {
            return objectMapper.writeValueAsString(dropPoints);
        } catch (JsonProcessingException e) {
            log.error("Error serializing drop points", e);
            throw new IllegalArgumentException("Invalid drop points format");
        }
    }
    
    private List<PickUpPoint> deserializePickUpPoints(String json) {
        try {
            return Arrays.asList(objectMapper.readValue(json, PickUpPoint[].class));
        } catch (JsonProcessingException e) {
            log.error("Error deserializing pick-up points", e);
            return List.of();
        }
    }
    
    private List<DropPoint> deserializeDropPoints(String json) {
        try {
            return Arrays.asList(objectMapper.readValue(json, DropPoint[].class));
        } catch (JsonProcessingException e) {
            log.error("Error deserializing drop points", e);
            return List.of();
        }
    }
    
    private RouteResponse mapToResponse(Route route) {
        return RouteResponse.builder()
                .id(route.getId())
                .schoolId(route.getSchoolId())
                .routeName(route.getRouteName())
                .vehicleId(route.getVehicleId())
                .startLocation(route.getStartLocation())
                .endLocation(route.getEndLocation())
                .pickUpPoints(deserializePickUpPoints(route.getPickUpPoints()))
                .dropPoints(deserializeDropPoints(route.getDropPoints()))
                .status(route.getStatus().name())
                .createdAt(route.getCreatedAt())
                .updatedAt(route.getUpdatedAt())
                .build();
    }
}
