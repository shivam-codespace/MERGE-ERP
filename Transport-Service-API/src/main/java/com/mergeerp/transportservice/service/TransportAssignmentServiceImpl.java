package com.mergeerp.transportservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mergeerp.transportservice.dto.request.StudentTransportAssignmentRequest;
import com.mergeerp.transportservice.dto.response.MyRouteResponse;
import com.mergeerp.transportservice.dto.response.StudentTransportAssignmentResponse;
import com.mergeerp.transportservice.entity.Route;
import com.mergeerp.transportservice.entity.StudentTransportAssignment;
import com.mergeerp.transportservice.entity.Vehicle;
import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.exception.AssignmentNotFoundException;
import com.mergeerp.transportservice.exception.RouteNotFoundException;
import com.mergeerp.transportservice.exception.VehicleNotFoundException;
import com.mergeerp.transportservice.model.DropPoint;
import com.mergeerp.transportservice.model.PickUpPoint;
import com.mergeerp.transportservice.repository.RouteRepository;
import com.mergeerp.transportservice.repository.StudentTransportAssignmentRepository;
import com.mergeerp.transportservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Transport Assignment Service Implementation
 * Implements business logic for student transport assignments
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransportAssignmentServiceImpl implements TransportAssignmentService {
    
    private final StudentTransportAssignmentRepository assignmentRepository;
    private final RouteRepository routeRepository;
    private final VehicleRepository vehicleRepository;
    private final ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public StudentTransportAssignmentResponse assignStudent(StudentTransportAssignmentRequest request, UUID userId) {
        log.info("Assigning student {} to route {}", request.getStudentId(), request.getRouteId());
        
        // Verify route exists
        Route route = routeRepository.findById(request.getRouteId())
                .orElseThrow(() -> new RouteNotFoundException("Route not found with ID: " + request.getRouteId()));
        
        // Check if student already has an active assignment
        if (assignmentRepository.existsByStudentIdAndRouteIdAndStatus(
                request.getStudentId(), request.getRouteId(), TransportStatus.ACTIVE)) {
            throw new IllegalArgumentException("Student is already assigned to this route");
        }
        
        // Verify vehicle exists and get capacity
        Vehicle vehicle = vehicleRepository.findById(route.getVehicleId())
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found for route"));
        
        // Check route capacity
        Long currentAssignments = assignmentRepository.countByRouteIdAndStatus(
                request.getRouteId(), TransportStatus.ACTIVE);
        
        if (currentAssignments >= vehicle.getCapacity()) {
            throw new IllegalArgumentException("Route has reached maximum capacity (" + vehicle.getCapacity() + ")");
        }
        
        // Validate pick-up point exists in route
        List<PickUpPoint> pickUpPoints = deserializePickUpPoints(route.getPickUpPoints());
        boolean pickUpPointExists = pickUpPoints.stream()
                .anyMatch(p -> p.getLocation().equalsIgnoreCase(request.getPickUpPoint()));
        
        if (!pickUpPointExists) {
            throw new IllegalArgumentException("Pick-up point '" + request.getPickUpPoint() + 
                    "' does not exist in route");
        }
        
        // Validate drop point exists in route
        List<DropPoint> dropPoints = deserializeDropPoints(route.getDropPoints());
        boolean dropPointExists = dropPoints.stream()
                .anyMatch(p -> p.getLocation().equalsIgnoreCase(request.getDropPoint()));
        
        if (!dropPointExists) {
            throw new IllegalArgumentException("Drop point '" + request.getDropPoint() + 
                    "' does not exist in route");
        }
        
        StudentTransportAssignment assignment = StudentTransportAssignment.builder()
                .studentId(request.getStudentId())
                .routeId(request.getRouteId())
                .pickUpPoint(request.getPickUpPoint())
                .dropPoint(request.getDropPoint())
                .assignedAt(LocalDateTime.now())
                .status(TransportStatus.ACTIVE)
                .build();
        
        StudentTransportAssignment savedAssignment = assignmentRepository.save(assignment);
        log.info("Student assigned successfully with ID: {}", savedAssignment.getId());
        
        return mapToResponse(savedAssignment);
    }
    
    @Override
    @Transactional
    public StudentTransportAssignmentResponse updateAssignment(UUID id, StudentTransportAssignmentRequest request, UUID userId) {
        log.info("Updating assignment with ID: {}", id);
        
        StudentTransportAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + id));
        
        // Verify route exists
        Route route = routeRepository.findById(request.getRouteId())
                .orElseThrow(() -> new RouteNotFoundException("Route not found with ID: " + request.getRouteId()));
        
        // Validate pick-up and drop points
        List<PickUpPoint> pickUpPoints = deserializePickUpPoints(route.getPickUpPoints());
        boolean pickUpPointExists = pickUpPoints.stream()
                .anyMatch(p -> p.getLocation().equalsIgnoreCase(request.getPickUpPoint()));
        
        if (!pickUpPointExists) {
            throw new IllegalArgumentException("Pick-up point does not exist in route");
        }
        
        List<DropPoint> dropPoints = deserializeDropPoints(route.getDropPoints());
        boolean dropPointExists = dropPoints.stream()
                .anyMatch(p -> p.getLocation().equalsIgnoreCase(request.getDropPoint()));
        
        if (!dropPointExists) {
            throw new IllegalArgumentException("Drop point does not exist in route");
        }
        
        assignment.setRouteId(request.getRouteId());
        assignment.setPickUpPoint(request.getPickUpPoint());
        assignment.setDropPoint(request.getDropPoint());
        
        StudentTransportAssignment updatedAssignment = assignmentRepository.save(assignment);
        log.info("Assignment updated successfully");
        
        return mapToResponse(updatedAssignment);
    }
    
    @Override
    public StudentTransportAssignmentResponse getAssignmentById(UUID id) {
        log.info("Fetching assignment with ID: {}", id);
        
        StudentTransportAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + id));
        
        return mapToResponse(assignment);
    }
    
    @Override
    public Page<StudentTransportAssignmentResponse> listAssignmentsByRoute(UUID routeId, Pageable pageable) {
        log.info("Listing assignments for route: {}", routeId);
        
        Page<StudentTransportAssignment> assignments = assignmentRepository.findByRouteIdAndStatus(
                routeId, TransportStatus.ACTIVE, pageable);
        
        return assignments.map(this::mapToResponse);
    }
    
    @Override
    public StudentTransportAssignmentResponse getAssignmentByStudent(UUID studentId) {
        log.info("Fetching assignment for student: {}", studentId);
        
        StudentTransportAssignment assignment = assignmentRepository.findByStudentIdAndStatus(
                studentId, TransportStatus.ACTIVE)
                .orElseThrow(() -> new AssignmentNotFoundException(
                        "No active assignment found for student: " + studentId));
        
        return mapToResponse(assignment);
    }
    
    @Override
    public Page<StudentTransportAssignmentResponse> listAllAssignments(UUID schoolId, UUID routeId, 
                                                                        TransportStatus status, Pageable pageable) {
        log.info("Listing all assignments - schoolId: {}, routeId: {}, status: {}", schoolId, routeId, status);
        
        Page<StudentTransportAssignment> assignments;
        
        if (schoolId != null) {
            assignments = assignmentRepository.findBySchoolIdAndStatus(schoolId, status, pageable);
        } else if (routeId != null) {
            assignments = assignmentRepository.findByRouteIdAndStatus(routeId, status, pageable);
        } else {
            assignments = assignmentRepository.findAll(pageable);
        }
        
        return assignments.map(this::mapToResponse);
    }
    
    @Override
    public MyRouteResponse getMyRoute(UUID userId, String role) {
        log.info("Fetching route for user: {} with role: {}", userId, role);
        
        // For students, userId is studentId
        // For parents, we would need to fetch child's studentId (simplified here)
        UUID studentId = userId;
        
        StudentTransportAssignment assignment = assignmentRepository.findByStudentIdAndStatus(
                studentId, TransportStatus.ACTIVE)
                .orElseThrow(() -> new AssignmentNotFoundException(
                        "No active transport assignment found"));
        
        Route route = routeRepository.findById(assignment.getRouteId())
                .orElseThrow(() -> new RouteNotFoundException("Route not found"));
        
        Vehicle vehicle = vehicleRepository.findById(route.getVehicleId())
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found"));
        
        // Find pick-up and drop times
        List<PickUpPoint> pickUpPoints = deserializePickUpPoints(route.getPickUpPoints());
        String pickUpTime = pickUpPoints.stream()
                .filter(p -> p.getLocation().equalsIgnoreCase(assignment.getPickUpPoint()))
                .findFirst()
                .map(PickUpPoint::getTime)
                .orElse("N/A");
        
        List<DropPoint> dropPoints = deserializeDropPoints(route.getDropPoints());
        String dropTime = dropPoints.stream()
                .filter(p -> p.getLocation().equalsIgnoreCase(assignment.getDropPoint()))
                .findFirst()
                .map(DropPoint::getTime)
                .orElse("N/A");
        
        return MyRouteResponse.builder()
                .assignmentId(assignment.getId())
                .routeName(route.getRouteName())
                .vehicleRegistration(vehicle.getRegistrationNumber())
                .vehicleType(vehicle.getVehicleType().name())
                .driverName(vehicle.getDriverName())
                .driverContact(vehicle.getDriverContact())
                .pickUpPoint(assignment.getPickUpPoint())
                .pickUpTime(pickUpTime)
                .dropPoint(assignment.getDropPoint())
                .dropTime(dropTime)
                .status(assignment.getStatus().name())
                .build();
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
    
    private StudentTransportAssignmentResponse mapToResponse(StudentTransportAssignment assignment) {
        return StudentTransportAssignmentResponse.builder()
                .id(assignment.getId())
                .studentId(assignment.getStudentId())
                .routeId(assignment.getRouteId())
                .pickUpPoint(assignment.getPickUpPoint())
                .dropPoint(assignment.getDropPoint())
                .assignedAt(assignment.getAssignedAt())
                .status(assignment.getStatus().name())
                .createdAt(assignment.getCreatedAt())
                .updatedAt(assignment.getUpdatedAt())
                .build();
    }
}
