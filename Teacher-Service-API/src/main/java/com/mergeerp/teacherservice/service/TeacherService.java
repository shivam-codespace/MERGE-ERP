package com.mergeerp.teacherservice.service;

import com.mergeerp.teacherservice.dto.request.TeacherCreateRequest;
import com.mergeerp.teacherservice.dto.request.TeacherStatusUpdateRequest;
import com.mergeerp.teacherservice.dto.request.TeacherUpdateRequest;
import com.mergeerp.teacherservice.dto.response.PaginatedResponse;
import com.mergeerp.teacherservice.dto.response.TeacherDashboardResponse;
import com.mergeerp.teacherservice.dto.response.TeacherResponse;
import com.mergeerp.teacherservice.enums.TeacherStatus;

import java.util.UUID;

public interface TeacherService {
    
    TeacherResponse createTeacher(TeacherCreateRequest request, UUID createdBy, UUID schoolAdminSchoolId);
    
    TeacherResponse getTeacherById(UUID teacherId, String role, UUID userId, UUID userSchoolId);
    
    PaginatedResponse<TeacherResponse> getAllTeachers(
            int page, 
            int size, 
            String role, 
            UUID userSchoolId,
            UUID schoolId,
            TeacherStatus status,
            String subject,
            String search
    );
    
    TeacherResponse updateTeacher(
            UUID teacherId, 
            TeacherUpdateRequest request, 
            String role, 
            UUID userId, 
            UUID userSchoolId
    );
    
    TeacherResponse updateStatus(
            UUID teacherId, 
            TeacherStatusUpdateRequest request, 
            String role, 
            UUID userSchoolId
    );
    
    void deleteTeacher(UUID teacherId, String role, UUID userSchoolId);
    
    TeacherDashboardResponse getTeacherDashboard(UUID teacherId, UUID requestingUserId);
    
    long getTeacherCountBySchool(UUID schoolId);
    
    long getTeacherCountByStatus(TeacherStatus status);
}
