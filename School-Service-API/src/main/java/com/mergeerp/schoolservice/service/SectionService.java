package com.mergeerp.schoolservice.service;

import com.mergeerp.schoolservice.dto.request.CreateSectionRequest;
import com.mergeerp.schoolservice.dto.request.UpdateSectionRequest;
import com.mergeerp.schoolservice.dto.response.SectionResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Section operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public interface SectionService {
    
    /**
     * Create a new section for a class
     */
    SectionResponse createSection(UUID classId, CreateSectionRequest request, UUID createdBy);
    
    /**
     * Update a section
     */
    SectionResponse updateSection(UUID id, UpdateSectionRequest request, UUID updatedBy);
    
    /**
     * Get all sections for a class
     */
    List<SectionResponse> getSections(UUID classId);
    
    /**
     * Get section by ID
     */
    SectionResponse getSectionById(UUID id);
    
    /**
     * Update section strength (called by Student-Service)
     */
    void updateSectionStrength(UUID sectionId, Integer newStrength);
    
    /**
     * Delete a section (soft delete)
     * Business Rule: Cannot delete if students exist
     */
    void deleteSection(UUID id);
}
