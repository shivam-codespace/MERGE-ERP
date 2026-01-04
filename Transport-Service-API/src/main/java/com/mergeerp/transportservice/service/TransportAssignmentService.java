package com.mergeerp.transportservice.service;

import com.mergeerp.transportservice.dto.request.StudentTransportAssignmentRequest;
import com.mergeerp.transportservice.dto.response.MyRouteResponse;
import com.mergeerp.transportservice.dto.response.StudentTransportAssignmentResponse;
import com.mergeerp.transportservice.enums.TransportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Transport Assignment Service Interface
 * Business logic for student transport assignments
 */
public interface TransportAssignmentService {
    
    StudentTransportAssignmentResponse assignStudent(StudentTransportAssignmentRequest request, UUID userId);
    
    StudentTransportAssignmentResponse updateAssignment(UUID id, StudentTransportAssignmentRequest request, UUID userId);
    
    StudentTransportAssignmentResponse getAssignmentById(UUID id);
    
    Page<StudentTransportAssignmentResponse> listAssignmentsByRoute(UUID routeId, Pageable pageable);
    
    StudentTransportAssignmentResponse getAssignmentByStudent(UUID studentId);
    
    Page<StudentTransportAssignmentResponse> listAllAssignments(UUID schoolId, UUID routeId, TransportStatus status, Pageable pageable);
    
    MyRouteResponse getMyRoute(UUID userId, String role);
}
