package com.mergeerp.schoolservice.service;

import com.mergeerp.schoolservice.dto.request.SchoolCreateRequest;
import com.mergeerp.schoolservice.dto.request.SchoolStatusUpdateRequest;
import com.mergeerp.schoolservice.dto.request.SchoolUpdateRequest;
import com.mergeerp.schoolservice.dto.response.PaginatedResponse;
import com.mergeerp.schoolservice.dto.response.SchoolDashboardResponse;
import com.mergeerp.schoolservice.dto.response.SchoolResponse;
import com.mergeerp.schoolservice.enums.SchoolStatus;
import com.mergeerp.schoolservice.enums.SchoolType;

import java.util.UUID;

public interface SchoolService {
    
    SchoolResponse createSchool(SchoolCreateRequest request, UUID createdBy);
    
    SchoolResponse getSchoolById(UUID schoolId, String role, UUID userSchoolId);
    
    PaginatedResponse<SchoolResponse> getAllSchools(
            int page,
            int size,
            String role,
            UUID userSchoolId,
            SchoolStatus status,
            SchoolType schoolType,
            String city,
            String search,
            String sortBy
    );
    
    SchoolResponse updateSchool(UUID schoolId, SchoolUpdateRequest request, String role, UUID userSchoolId);
    
    SchoolResponse updateSchoolStatus(UUID schoolId, SchoolStatusUpdateRequest request);
    
    void deleteSchool(UUID schoolId);
    
    SchoolResponse assignAdminToSchool(UUID schoolId, UUID adminId);
    
    SchoolDashboardResponse getSchoolDashboard(UUID schoolId, String role, UUID userSchoolId);
    
    long getSchoolCountByStatus(SchoolStatus status);
    
    long getSchoolCountByType(SchoolType schoolType);
}
