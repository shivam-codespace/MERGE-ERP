package com.mergeerp.assignmentservice.service;

import com.mergeerp.assignmentservice.dto.request.CreateAssignmentRequest;
import com.mergeerp.assignmentservice.dto.request.UpdateAssignmentRequest;
import com.mergeerp.assignmentservice.dto.response.AssignmentResponse;
import com.mergeerp.assignmentservice.entity.Assignment;
import com.mergeerp.assignmentservice.enums.AssignmentStatus;
import com.mergeerp.assignmentservice.exception.AssignmentNotFoundException;
import com.mergeerp.assignmentservice.exception.UnauthorizedAccessException;
import com.mergeerp.assignmentservice.repository.AssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AssignmentServiceImpl implements AssignmentService {
    
    private final AssignmentRepository assignmentRepository;
    private final FileStorageService fileStorageService;
    private final ModelMapper modelMapper;
    
    @Override
    public AssignmentResponse createAssignment(CreateAssignmentRequest request, UUID teacherId) {
        log.info("Creating assignment: {} by teacher: {}", request.getTitle(), teacherId);
        
        Assignment assignment = new Assignment();
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setDueDate(request.getDueDate());
        assignment.setClassId(request.getClassId());
        assignment.setSubjectId(request.getSubjectId());
        assignment.setSchoolId(request.getSchoolId());
        assignment.setCreatedByTeacherId(teacherId);
        assignment.setStatus(AssignmentStatus.DRAFT);
        
        // Handle file upload
        if (request.getAttachment() != null && !request.getAttachment().isEmpty()) {
            String fileUrl = fileStorageService.storeFile(request.getAttachment(), "assignments");
            assignment.setAttachmentUrl(fileUrl);
        }
        
        Assignment savedAssignment = assignmentRepository.save(assignment);
        log.info("Assignment created successfully with ID: {}", savedAssignment.getId());
        
        return mapToResponse(savedAssignment);
    }
    
    @Override
    public AssignmentResponse updateAssignment(UUID id, UpdateAssignmentRequest request, UUID teacherId) {
        log.info("Updating assignment: {} by teacher: {}", id, teacherId);
        
        Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + id));
        
        // Check if teacher owns this assignment
        if (!assignment.getCreatedByTeacherId().equals(teacherId)) {
            throw new UnauthorizedAccessException("You are not authorized to update this assignment");
        }
        
        // Update fields if provided
        if (request.getTitle() != null) {
            assignment.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            assignment.setDescription(request.getDescription());
        }
        if (request.getDueDate() != null) {
            assignment.setDueDate(request.getDueDate());
        }
        
        // Handle file upload
        if (request.getAttachment() != null && !request.getAttachment().isEmpty()) {
            // Delete old file if exists
            if (assignment.getAttachmentUrl() != null) {
                try {
                    fileStorageService.deleteFile(assignment.getAttachmentUrl());
                } catch (Exception e) {
                    log.warn("Failed to delete old attachment: {}", e.getMessage());
                }
            }
            String fileUrl = fileStorageService.storeFile(request.getAttachment(), "assignments");
            assignment.setAttachmentUrl(fileUrl);
        }
        
        Assignment updatedAssignment = assignmentRepository.save(assignment);
        log.info("Assignment updated successfully: {}", id);
        
        return mapToResponse(updatedAssignment);
    }

    
    @Override
    public void deleteAssignment(UUID id, UUID teacherId) {
        log.info("Deleting assignment: {} by teacher: {}", id, teacherId);
        
        Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + id));
        
        // Check if teacher owns this assignment
        if (!assignment.getCreatedByTeacherId().equals(teacherId)) {
            throw new UnauthorizedAccessException("You are not authorized to delete this assignment");
        }
        
        // Delete attachment if exists
        if (assignment.getAttachmentUrl() != null) {
            try {
                fileStorageService.deleteFile(assignment.getAttachmentUrl());
            } catch (Exception e) {
                log.warn("Failed to delete attachment: {}", e.getMessage());
            }
        }
        
        assignmentRepository.delete(assignment);
        log.info("Assignment deleted successfully: {}", id);
    }
    
    @Override
    public AssignmentResponse publishAssignment(UUID id, UUID teacherId) {
        log.info("Publishing assignment: {} by teacher: {}", id, teacherId);
        
        Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + id));
        
        // Check if teacher owns this assignment
        if (!assignment.getCreatedByTeacherId().equals(teacherId)) {
            throw new UnauthorizedAccessException("You are not authorized to publish this assignment");
        }
        
        assignment.setStatus(AssignmentStatus.PUBLISHED);
        Assignment publishedAssignment = assignmentRepository.save(assignment);
        log.info("Assignment published successfully: {}", id);
        
        return mapToResponse(publishedAssignment);
    }
    
    @Override
    @Transactional(readOnly = true)
    public AssignmentResponse getAssignmentById(UUID id) {
        log.info("Fetching assignment: {}", id);
        
        Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + id));
        
        return mapToResponse(assignment);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AssignmentResponse> listAssignmentsByClass(UUID classId, Pageable pageable) {
        log.info("Listing assignments for class: {}", classId);
        
        Page<Assignment> assignments = assignmentRepository.findByClassId(classId, pageable);
        return assignments.map(this::mapToResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AssignmentResponse> listAssignmentsByTeacher(UUID teacherId, Pageable pageable) {
        log.info("Listing assignments for teacher: {}", teacherId);
        
        Page<Assignment> assignments = assignmentRepository.findByCreatedByTeacherId(teacherId, pageable);
        return assignments.map(this::mapToResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AssignmentResponse> searchAssignments(String title, UUID classId, AssignmentStatus status, Pageable pageable) {
        log.info("Searching assignments with title: {}, classId: {}, status: {}", title, classId, status);
        
        Page<Assignment> assignments = assignmentRepository.searchAssignments(title, classId, status, pageable);
        return assignments.map(this::mapToResponse);
    }
    
    private AssignmentResponse mapToResponse(Assignment assignment) {
        AssignmentResponse response = modelMapper.map(assignment, AssignmentResponse.class);
        response.setStatus(assignment.getStatus().name());
        return response;
    }
}
