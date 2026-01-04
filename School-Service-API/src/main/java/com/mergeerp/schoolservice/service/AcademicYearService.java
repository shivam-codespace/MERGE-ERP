package com.mergeerp.schoolservice.service;

import com.mergeerp.schoolservice.dto.request.CreateAcademicYearRequest;
import com.mergeerp.schoolservice.dto.request.UpdateAcademicYearRequest;
import com.mergeerp.schoolservice.dto.response.AcademicYearResponse;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for Academic Year operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public interface AcademicYearService {
    
    /**
     * Create a new academic year for a school
     */
    AcademicYearResponse createAcademicYear(UUID schoolId, CreateAcademicYearRequest request, UUID createdBy);
    
    /**
     * Activate an academic year (deactivates others for the same school)
     * Business Rule: Only ONE active academic year per school
     */
    AcademicYearResponse activateAcademicYear(UUID academicYearId, UUID updatedBy);
    
    /**
     * Update an academic year
     */
    AcademicYearResponse updateAcademicYear(UUID id, UpdateAcademicYearRequest request, UUID updatedBy);
    
    /**
     * Get all academic years for a school
     */
    List<AcademicYearResponse> getAcademicYears(UUID schoolId);
    
    /**
     * Get academic year by ID
     */
    AcademicYearResponse getAcademicYearById(UUID id);
    
    /**
     * Get active academic year for a school
     */
    Optional<AcademicYearResponse> getActiveAcademicYear(UUID schoolId);
    
    /**
     * Delete an academic year (soft delete)
     * Business Rule: Cannot delete if classes exist
     */
    void deleteAcademicYear(UUID id);
}
