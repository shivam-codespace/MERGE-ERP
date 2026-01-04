package com.mergeerp.transportservice.service;

import com.mergeerp.transportservice.dto.request.RouteRequest;
import com.mergeerp.transportservice.dto.response.RouteResponse;
import com.mergeerp.transportservice.enums.TransportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Route Service Interface
 * Business logic for route management
 */
public interface RouteService {
    
    RouteResponse createRoute(RouteRequest request, UUID userId);
    
    RouteResponse updateRoute(UUID id, RouteRequest request, UUID userId);
    
    RouteResponse getRouteById(UUID id);
    
    Page<RouteResponse> listRoutes(UUID schoolId, UUID vehicleId, TransportStatus status, Pageable pageable);
    
    void deactivateRoute(UUID id, UUID userId);
}
