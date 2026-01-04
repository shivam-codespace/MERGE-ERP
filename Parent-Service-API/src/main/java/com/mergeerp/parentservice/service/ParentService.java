package com.mergeerp.parentservice.service;

import com.mergeerp.parentservice.dto.*;
import com.mergeerp.parentservice.enums.ParentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Parent operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public interface ParentService {
    
    /**
     * Create a new parent and sync with Auth-Service
     */
    ParentResponse createParent(CreateParentRequest request, UUID schoolId, UUID createdBy);
    
    /**
     * Update an existing parent
     */
    ParentResponse updateParent(UUID parentId, UpdateParentRequest request, UUID schoolId, UUID updatedBy);
    
    /**
     * Get parent by ID with tenant scoping
     */
    ParentResponse getParentById(UUID parentId, UUID schoolId);
    
    /**
     * Get parent with mapped students
     */
    ParentWithStudentsResponse getParentWithStudents(UUID parentId, UUID schoolId);
    
    /**
     * Get all parents by school with pagination
     */
    Page<ParentResponse> getAllParents(UUID schoolId, Pageable pageable);
    
    /**
     * Get parents by status
     */
    Page<ParentResponse> getParentsByStatus(UUID schoolId, ParentStatus status, Pageable pageable);
    
    /**
     * Search parents by name, email, or phone
     */
    Page<ParentResponse> searchParents(UUID schoolId, String searchTerm, Pageable pageable);
    
    /**
     * Get all parents of a specific student
     */
    List<ParentResponse> getParentsByStudent(UUID studentId, UUID schoolId);
    
    /**
     * Map a parent to a student
     */
    void mapParentToStudent(UUID parentId, MapParentStudentRequest request, UUID schoolId, UUID createdBy);
    
    /**
     * Unmap a parent from a student
     */
    void unmapParentFromStudent(UUID parentId, UUID studentId, UUID schoolId, UUID updatedBy);
    
    /**
     * Activate a parent account
     */
    ParentResponse activateParent(UUID parentId, UUID schoolId, UUID updatedBy);
    
    /**
     * Deactivate a parent account
     */
    ParentResponse deactivateParent(UUID parentId, UUID schoolId, UUID updatedBy);
    
    /**
     * Soft delete a parent (deactivate and unmap all students)
     */
    void deleteParent(UUID parentId, UUID schoolId, UUID deletedBy);
}
