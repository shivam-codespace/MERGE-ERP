package com.mergeerp.assignmentservice.service;

import com.mergeerp.assignmentservice.dto.request.CreateAssignmentRequest;
import com.mergeerp.assignmentservice.dto.request.UpdateAssignmentRequest;
import com.mergeerp.assignmentservice.dto.response.AssignmentResponse;
import com.mergeerp.assignmentservice.enums.AssignmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AssignmentService {
    
    AssignmentResponse createAssignment(CreateAssignmentRequest request, UUID teacherId);
    
    AssignmentResponse updateAssignment(UUID id, UpdateAssignmentRequest request, UUID teacherId);
    
    void deleteAssignment(UUID id, UUID teacherId);
    
    AssignmentResponse publishAssignment(UUID id, UUID teacherId);
    
    AssignmentResponse getAssignmentById(UUID id);
    
    Page<AssignmentResponse> listAssignmentsByClass(UUID classId, Pageable pageable);
    
    Page<AssignmentResponse> listAssignmentsByTeacher(UUID teacherId, Pageable pageable);
    
    Page<AssignmentResponse> searchAssignments(String title, UUID classId, AssignmentStatus status, Pageable pageable);
}
