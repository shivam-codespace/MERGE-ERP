package com.mergeerp.transportservice.controller;

import com.mergeerp.transportservice.dto.request.RouteRequest;
import com.mergeerp.transportservice.dto.response.ApiResponse;
import com.mergeerp.transportservice.dto.response.RouteResponse;
import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.service.RouteService;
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
 * Route Controller
 * REST API endpoints for route management
 */
@RestController
@RequestMapping("/transport/routes")
@RequiredArgsConstructor
@Tag(name = "Route Management", description = "APIs for managing transport routes")
@SecurityRequirement(name = "bearerAuth")
public class RouteController {
    
    private final RouteService routeService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TRANSPORT_MANAGER')")
    @Operation(summary = "Create route", description = "Create a new transport route")
    public ResponseEntity<ApiResponse<RouteResponse>> createRoute(
            @Valid @RequestBody RouteRequest request,
            @RequestAttribute("userId") UUID userId) {
        
        RouteResponse route = routeService.createRoute(request, userId);
        return new ResponseEntity<>(
                ApiResponse.success("Route created successfully", route),
                HttpStatus.CREATED
        );
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TRANSPORT_MANAGER')")
    @Operation(summary = "Update route", description = "Update existing route details")
    public ResponseEntity<ApiResponse<RouteResponse>> updateRoute(
            @PathVariable UUID id,
            @Valid @RequestBody RouteRequest request,
            @RequestAttribute("userId") UUID userId) {
        
        RouteResponse route = routeService.updateRoute(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success("Route updated successfully", route));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TRANSPORT_MANAGER', 'TEACHER')")
    @Operation(summary = "Get route by ID", description = "Retrieve route details by ID")
    public ResponseEntity<ApiResponse<RouteResponse>> getRouteById(@PathVariable UUID id) {
        RouteResponse route = routeService.getRouteById(id);
        return ResponseEntity.ok(ApiResponse.success("Route retrieved successfully", route));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TRANSPORT_MANAGER', 'TEACHER')")
    @Operation(summary = "List routes", description = "Get paginated list of routes with filters")
    public ResponseEntity<ApiResponse<Page<RouteResponse>>> listRoutes(
            @RequestParam(required = false) UUID schoolId,
            @RequestParam(required = false) UUID vehicleId,
            @RequestParam(required = false) TransportStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<RouteResponse> routes = routeService.listRoutes(schoolId, vehicleId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Routes retrieved successfully", routes));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Deactivate route", description = "Deactivate a route (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deactivateRoute(
            @PathVariable UUID id,
            @RequestAttribute("userId") UUID userId) {
        
        routeService.deactivateRoute(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Route deactivated successfully", null));
    }
}
