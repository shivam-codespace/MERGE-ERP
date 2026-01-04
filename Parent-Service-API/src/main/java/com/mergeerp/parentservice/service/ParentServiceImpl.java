package com.mergeerp.parentservice.service;

import com.mergeerp.parentservice.client.AuthServiceClient;
import com.mergeerp.parentservice.client.NotificationServiceClient;
import com.mergeerp.parentservice.dto.*;
import com.mergeerp.parentservice.entity.Parent;
import com.mergeerp.parentservice.entity.ParentStudentMapping;
import com.mergeerp.parentservice.enums.ParentStatus;
import com.mergeerp.parentservice.exception.*;
import com.mergeerp.parentservice.repository.ParentRepository;
import com.mergeerp.parentservice.repository.ParentStudentMappingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service implementation for Parent operations with full business logic
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ParentServiceImpl implements ParentService {
    
    private final ParentRepository parentRepository;
    private final ParentStudentMappingRepository mappingRepository;
    private final AuthServiceClient authServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    
    @Override
    @Transactional
    public ParentResponse createParent(CreateParentRequest request, UUID schoolId, UUID createdBy) {
        log.info("Creating parent with email: {} for school: {}", request.getEmail(), schoolId);
        
        // Validate email uniqueness within school
        if (parentRepository.existsByEmailAndSchoolId(request.getEmail(), schoolId)) {
            throw new DuplicateParentException("Parent with email " + request.getEmail() + " already exists in this school");
        }
        
        // Create parent entity
        Parent parent = Parent.builder()
                .schoolId(schoolId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .gender(request.getGender())
                .address(request.getAddress())
                .status(ParentStatus.ACTIVE)
                .createdBy(createdBy)
                .build();
        
        // Save parent first
        parent = parentRepository.save(parent);
        log.info("Parent created with ID: {}", parent.getId());
        
        // Create user account in Auth-Service
        try {
            CreateUserRequest userRequest = CreateUserRequest.builder()
                    .schoolId(schoolId)
                    .username(request.getEmail())
                    .email(request.getEmail())
                    .password(request.getPassword())
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .role("PARENT")
                    .enabled(true)
                    .build();
            
            UserResponse userResponse = authServiceClient.createUser(userRequest);
            parent.setUserId(userResponse.getId());
            parent = parentRepository.save(parent);
            
            log.info("User account created in Auth-Service with ID: {}", userResponse.getId());
        } catch (Exception e) {
            log.error("Failed to create user account in Auth-Service: {}", e.getMessage(), e);
            // Rollback will happen automatically due to @Transactional
            throw new RuntimeException("Failed to create user account: " + e.getMessage(), e);
        }
        
        // Send welcome notification (non-blocking)
        try {
            sendParentCreatedNotification(parent);
        } catch (Exception e) {
            log.warn("Failed to send welcome notification: {}", e.getMessage());
            // Don't fail the operation if notification fails
        }
        
        // TODO: Publish PARENT_CREATED event
        
        return mapToParentResponse(parent);
    }
    
    @Override
    @Transactional
    public ParentResponse updateParent(UUID parentId, UpdateParentRequest request, UUID schoolId, UUID updatedBy) {
        log.info("Updating parent: {} for school: {}", parentId, schoolId);
        
        // Find parent with tenant scoping
        Parent parent = parentRepository.findByIdAndSchoolId(parentId, schoolId)
                .orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + parentId));
        
        // Check email uniqueness if email is being updated
        if (request.getEmail() != null && !request.getEmail().equals(parent.getEmail())) {
            if (parentRepository.existsByEmailAndSchoolIdExcludingId(request.getEmail(), schoolId, parentId)) {
                throw new DuplicateParentException("Parent with email " + request.getEmail() + " already exists in this school");
            }
        }
        
        // Update fields
        boolean emailChanged = false;
        if (request.getFirstName() != null) {
            parent.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            parent.setLastName(request.getLastName());
        }
        if (request.getEmail() != null && !request.getEmail().equals(parent.getEmail())) {
            parent.setEmail(request.getEmail());
            emailChanged = true;
        }
        if (request.getPhone() != null) {
            parent.setPhone(request.getPhone());
        }
        if (request.getGender() != null) {
            parent.setGender(request.getGender());
        }
        if (request.getAddress() != null) {
            parent.setAddress(request.getAddress());
        }
        parent.setUpdatedBy(updatedBy);
        
        parent = parentRepository.save(parent);
        
        // Sync with Auth-Service if email changed or name changed
        if (parent.getUserId() != null && (emailChanged || request.getFirstName() != null || request.getLastName() != null)) {
            try {
                UpdateUserRequest userRequest = UpdateUserRequest.builder()
                        .email(parent.getEmail())
                        .firstName(parent.getFirstName())
                        .lastName(parent.getLastName())
                        .enabled(parent.getStatus() == ParentStatus.ACTIVE)
                        .build();
                
                authServiceClient.updateUser(parent.getUserId(), userRequest);
                log.info("User account updated in Auth-Service");
            } catch (Exception e) {
                log.error("Failed to update user account in Auth-Service: {}", e.getMessage());
                // Don't fail the operation, but log the error
            }
        }
        
        // Send update notification (non-blocking)
        try {
            sendParentUpdatedNotification(parent);
        } catch (Exception e) {
            log.warn("Failed to send update notification: {}", e.getMessage());
        }
        
        // TODO: Publish PARENT_UPDATED event
        
        return mapToParentResponse(parent);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ParentResponse getParentById(UUID parentId, UUID schoolId) {
        log.info("Fetching parent: {} for school: {}", parentId, schoolId);
        
        Parent parent = parentRepository.findByIdAndSchoolId(parentId, schoolId)
                .orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + parentId));
        
        return mapToParentResponse(parent);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ParentWithStudentsResponse getParentWithStudents(UUID parentId, UUID schoolId) {
        log.info("Fetching parent with students: {} for school: {}", parentId, schoolId);
        
        Parent parent = parentRepository.findByIdAndSchoolId(parentId, schoolId)
                .orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + parentId));
        
        List<ParentStudentMapping> mappings = mappingRepository.findByParentIdAndIsActive(parentId, true);
        
        List<StudentInfo> students = mappings.stream()
                .map(this::mapToStudentInfo)
                .collect(Collectors.toList());
        
        return ParentWithStudentsResponse.builder()
                .id(parent.getId())
                .schoolId(parent.getSchoolId())
                .firstName(parent.getFirstName())
                .lastName(parent.getLastName())
                .email(parent.getEmail())
                .phone(parent.getPhone())
                .gender(parent.getGender())
                .address(parent.getAddress())
                .status(parent.getStatus())
                .userId(parent.getUserId())
                .createdAt(parent.getCreatedAt())
                .updatedAt(parent.getUpdatedAt())
                .students(students)
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ParentResponse> getAllParents(UUID schoolId, Pageable pageable) {
        log.info("Fetching all parents for school: {}", schoolId);
        
        Page<Parent> parents = parentRepository.findBySchoolId(schoolId, pageable);
        return parents.map(this::mapToParentResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ParentResponse> getParentsByStatus(UUID schoolId, ParentStatus status, Pageable pageable) {
        log.info("Fetching parents by status: {} for school: {}", status, schoolId);
        
        Page<Parent> parents = parentRepository.findBySchoolIdAndStatus(schoolId, status, pageable);
        return parents.map(this::mapToParentResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ParentResponse> searchParents(UUID schoolId, String searchTerm, Pageable pageable) {
        log.info("Searching parents with term: {} for school: {}", searchTerm, schoolId);
        
        Page<Parent> parents = parentRepository.searchParents(schoolId, searchTerm, pageable);
        return parents.map(this::mapToParentResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ParentResponse> getParentsByStudent(UUID studentId, UUID schoolId) {
        log.info("Fetching parents for student: {} in school: {}", studentId, schoolId);
        
        List<ParentStudentMapping> mappings = mappingRepository.findByStudentIdAndIsActive(studentId, true);
        
        return mappings.stream()
                .map(mapping -> parentRepository.findByIdAndSchoolId(mapping.getParentId(), schoolId))
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .map(this::mapToParentResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void mapParentToStudent(UUID parentId, MapParentStudentRequest request, UUID schoolId, UUID createdBy) {
        log.info("Mapping parent: {} to student: {} for school: {}", parentId, request.getStudentId(), schoolId);
        
        // Validate parent exists and belongs to school
        Parent parent = parentRepository.findByIdAndSchoolId(parentId, schoolId)
                .orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + parentId));
        
        // Check if parent is active
        if (parent.getStatus() != ParentStatus.ACTIVE) {
            throw new IllegalArgumentException("Cannot map inactive parent to student");
        }
        
        // TODO: Validate student exists in same school (requires Student-Service integration)
        // For now, we'll assume the student exists
        
        // Check if mapping already exists
        if (mappingRepository.existsByParentIdAndStudentIdAndIsActive(parentId, request.getStudentId(), true)) {
            throw new DuplicateMappingException("Parent is already mapped to this student");
        }
        
        // Check business rule: student can have 1-4 parents
        long existingParentsCount = mappingRepository.countByStudentIdAndIsActive(request.getStudentId(), true);
        if (existingParentsCount >= 4) {
            throw new IllegalArgumentException("Student already has maximum number of parents (4)");
        }
        
        // Create mapping
        ParentStudentMapping mapping = ParentStudentMapping.builder()
                .parentId(parentId)
                .studentId(request.getStudentId())
                .mappingType(request.getMappingType())
                .relationshipDescription(request.getRelationshipDescription())
                .isActive(true)
                .createdBy(createdBy)
                .build();
        
        mappingRepository.save(mapping);
        log.info("Parent-student mapping created successfully");
        
        // Send notification (non-blocking)
        try {
            sendParentMappedNotification(parent, request.getStudentId());
        } catch (Exception e) {
            log.warn("Failed to send mapping notification: {}", e.getMessage());
        }
        
        // TODO: Publish PARENT_STUDENT_MAPPED event
    }
    
    @Override
    @Transactional
    public void unmapParentFromStudent(UUID parentId, UUID studentId, UUID schoolId, UUID updatedBy) {
        log.info("Unmapping parent: {} from student: {} for school: {}", parentId, studentId, schoolId);
        
        // Validate parent exists and belongs to school
        Parent parent = parentRepository.findByIdAndSchoolId(parentId, schoolId)
                .orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + parentId));
        
        // Find mapping
        ParentStudentMapping mapping = mappingRepository.findByParentIdAndStudentIdAndIsActive(parentId, studentId, true)
                .orElseThrow(() -> new IllegalArgumentException("No active mapping found between parent and student"));
        
        // Deactivate mapping (soft delete)
        mapping.setIsActive(false);
        mapping.setUpdatedBy(updatedBy);
        mappingRepository.save(mapping);
        
        log.info("Parent-student mapping deactivated successfully");
        
        // Send notification (non-blocking)
        try {
            sendParentUnmappedNotification(parent, studentId);
        } catch (Exception e) {
            log.warn("Failed to send unmapping notification: {}", e.getMessage());
        }
        
        // TODO: Publish PARENT_STUDENT_UNMAPPED event
    }
    
    @Override
    @Transactional
    public ParentResponse activateParent(UUID parentId, UUID schoolId, UUID updatedBy) {
        log.info("Activating parent: {} for school: {}", parentId, schoolId);
        
        Parent parent = parentRepository.findByIdAndSchoolId(parentId, schoolId)
                .orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + parentId));
        
        parent.setStatus(ParentStatus.ACTIVE);
        parent.setUpdatedBy(updatedBy);
        parent = parentRepository.save(parent);
        
        // Enable user account in Auth-Service
        if (parent.getUserId() != null) {
            try {
                authServiceClient.enableUser(parent.getUserId());
                log.info("User account enabled in Auth-Service");
            } catch (Exception e) {
                log.error("Failed to enable user account in Auth-Service: {}", e.getMessage());
            }
        }
        
        return mapToParentResponse(parent);
    }
    
    @Override
    @Transactional
    public ParentResponse deactivateParent(UUID parentId, UUID schoolId, UUID updatedBy) {
        log.info("Deactivating parent: {} for school: {}", parentId, schoolId);
        
        Parent parent = parentRepository.findByIdAndSchoolId(parentId, schoolId)
                .orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + parentId));
        
        parent.setStatus(ParentStatus.INACTIVE);
        parent.setUpdatedBy(updatedBy);
        parent = parentRepository.save(parent);
        
        // Disable user account in Auth-Service
        if (parent.getUserId() != null) {
            try {
                authServiceClient.disableUser(parent.getUserId());
                log.info("User account disabled in Auth-Service");
            } catch (Exception e) {
                log.error("Failed to disable user account in Auth-Service: {}", e.getMessage());
            }
        }
        
        // Send notification (non-blocking)
        try {
            sendParentDeactivatedNotification(parent);
        } catch (Exception e) {
            log.warn("Failed to send deactivation notification: {}", e.getMessage());
        }
        
        return mapToParentResponse(parent);
    }
    
    @Override
    @Transactional
    public void deleteParent(UUID parentId, UUID schoolId, UUID deletedBy) {
        log.info("Deleting parent: {} for school: {}", parentId, schoolId);
        
        Parent parent = parentRepository.findByIdAndSchoolId(parentId, schoolId)
                .orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + parentId));
        
        // Deactivate all student mappings
        List<ParentStudentMapping> mappings = mappingRepository.findByParentIdAndIsActive(parentId, true);
        for (ParentStudentMapping mapping : mappings) {
            mapping.setIsActive(false);
            mapping.setUpdatedBy(deletedBy);
        }
        mappingRepository.saveAll(mappings);
        
        // Deactivate parent
        parent.setStatus(ParentStatus.INACTIVE);
        parent.setUpdatedBy(deletedBy);
        parentRepository.save(parent);
        
        // Disable user account in Auth-Service
        if (parent.getUserId() != null) {
            try {
                authServiceClient.disableUser(parent.getUserId());
                log.info("User account disabled in Auth-Service");
            } catch (Exception e) {
                log.error("Failed to disable user account in Auth-Service: {}", e.getMessage());
            }
        }
        
        log.info("Parent deleted successfully (soft delete)");
        
        // TODO: Publish PARENT_DELETED event
    }
    
    // Helper methods
    
    private ParentResponse mapToParentResponse(Parent parent) {
        return ParentResponse.builder()
                .id(parent.getId())
                .schoolId(parent.getSchoolId())
                .firstName(parent.getFirstName())
                .lastName(parent.getLastName())
                .email(parent.getEmail())
                .phone(parent.getPhone())
                .gender(parent.getGender())
                .address(parent.getAddress())
                .status(parent.getStatus())
                .userId(parent.getUserId())
                .createdAt(parent.getCreatedAt())
                .updatedAt(parent.getUpdatedAt())
                .build();
    }
    
    private StudentInfo mapToStudentInfo(ParentStudentMapping mapping) {
        // TODO: Fetch student details from Student-Service
        return StudentInfo.builder()
                .studentId(mapping.getStudentId())
                .studentName("Student Name") // Placeholder
                .studentEmail("student@example.com") // Placeholder
                .mappingType(mapping.getMappingType())
                .relationshipDescription(mapping.getRelationshipDescription())
                .isActive(mapping.getIsActive())
                .mappedAt(mapping.getCreatedAt())
                .build();
    }
    
    private void sendParentCreatedNotification(Parent parent) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("parentName", parent.getFirstName() + " " + parent.getLastName());
        templateData.put("email", parent.getEmail());
        
        NotificationRequest notification = NotificationRequest.builder()
                .recipientId(parent.getId())
                .recipientEmail(parent.getEmail())
                .notificationType("EMAIL")
                .subject("Welcome to School ERP System")
                .message("Your parent account has been created successfully.")
                .templateData(templateData)
                .build();
        
        notificationServiceClient.sendNotification(notification);
    }
    
    private void sendParentUpdatedNotification(Parent parent) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("parentName", parent.getFirstName() + " " + parent.getLastName());
        
        NotificationRequest notification = NotificationRequest.builder()
                .recipientId(parent.getId())
                .recipientEmail(parent.getEmail())
                .notificationType("EMAIL")
                .subject("Parent Account Updated")
                .message("Your parent account information has been updated.")
                .templateData(templateData)
                .build();
        
        notificationServiceClient.sendNotification(notification);
    }
    
    private void sendParentMappedNotification(Parent parent, UUID studentId) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("parentName", parent.getFirstName() + " " + parent.getLastName());
        templateData.put("studentId", studentId.toString());
        
        NotificationRequest notification = NotificationRequest.builder()
                .recipientId(parent.getId())
                .recipientEmail(parent.getEmail())
                .notificationType("EMAIL")
                .subject("Student Mapped to Your Account")
                .message("A student has been mapped to your parent account.")
                .templateData(templateData)
                .build();
        
        notificationServiceClient.sendNotification(notification);
    }
    
    private void sendParentUnmappedNotification(Parent parent, UUID studentId) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("parentName", parent.getFirstName() + " " + parent.getLastName());
        templateData.put("studentId", studentId.toString());
        
        NotificationRequest notification = NotificationRequest.builder()
                .recipientId(parent.getId())
                .recipientEmail(parent.getEmail())
                .notificationType("EMAIL")
                .subject("Student Unmapped from Your Account")
                .message("A student has been unmapped from your parent account.")
                .templateData(templateData)
                .build();
        
        notificationServiceClient.sendNotification(notification);
    }
    
    private void sendParentDeactivatedNotification(Parent parent) {
        Map<String, Object> templateData = new HashMap<>();
        templateData.put("parentName", parent.getFirstName() + " " + parent.getLastName());
        
        NotificationRequest notification = NotificationRequest.builder()
                .recipientId(parent.getId())
                .recipientEmail(parent.getEmail())
                .notificationType("EMAIL")
                .subject("Parent Account Deactivated")
                .message("Your parent account has been deactivated.")
                .templateData(templateData)
                .build();
        
        notificationServiceClient.sendNotification(notification);
    }
}
