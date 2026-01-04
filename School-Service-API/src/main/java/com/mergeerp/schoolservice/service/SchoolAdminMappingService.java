package com.mergeerp.schoolservice.service;

import com.mergeerp.schoolservice.dto.request.AssignSchoolAdminRequest;
import com.mergeerp.schoolservice.dto.response.SchoolAdminMappingResponse;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for School Admin Mapping operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public interface SchoolAdminMappingService {
    
    /**
     * Assign a school admin (deactivates previous admin)
     * Business Rule: Only ONE active admin per school
     */
    SchoolAdminMappingResponse assignAdmin(UUID schoolId, AssignSchoolAdminRequest request, UUID assignedBy);
    
    /**
     * Get active admin for a school
     */
    Optional<SchoolAdminMappingResponse> getActiveAdmin(UUID schoolId);
    
    /**
     * Remove/deactivate admin for a school
     */
    void removeAdmin(UUID schoolId, UUID removedBy);
    
    /**
     * Get admin history for a school
     */
    List<SchoolAdminMappingResponse> getAdminHistory(UUID schoolId);
}
