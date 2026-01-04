package com.mergeerp.schoolservice.service;

import com.mergeerp.schoolservice.dto.request.CreateClassRequest;
import com.mergeerp.schoolservice.dto.request.UpdateClassRequest;
import com.mergeerp.schoolservice.dto.response.ClassResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Class operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public interface ClassService {
    
    /**
     * Create a new class for a school
     */
    ClassResponse createClass(UUID schoolId, CreateClassRequest request, UUID createdBy);
    
    /**
     * Update a class
     */
    ClassResponse updateClass(UUID id, UpdateClassRequest request, UUID updatedBy);
    
    /**
     * Get all classes for a school and academic year
     */
    List<ClassResponse> getClasses(UUID schoolId, UUID academicYearId);
    
    /**
     * Get class by ID
     */
    ClassResponse getClassById(UUID id);
    
    /**
     * Delete a class (soft delete)
     * Business Rule: Cannot delete if sections exist
     */
    void deleteClass(UUID id);
}
