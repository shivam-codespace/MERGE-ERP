package com.mergeerp.studentservice.service;

import com.mergeerp.studentservice.dto.request.UpdateStudentStatusRequest;
import com.mergeerp.studentservice.dto.response.StudentResponse;
import com.mergeerp.studentservice.enums.StudentStatus;

import java.util.UUID;

/**
 * Student Management Service
 * Handles business logic for student management operations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public interface StudentManagementService {
    
    /**
     * Generate admission number for a student
     * Format: SCH{schoolCode}-{year}-{sequence}
     * Example: SCH001-2024-0001
     */
    String generateAdmissionNumber(UUID schoolId);
    
    /**
     * Assign roll number to a student in a class-section
     * Auto-increments based on existing students
     */
    String assignRollNumber(UUID classId, UUID sectionId);
    
    /**
     * Update student status with validation and history tracking
     */
    StudentResponse updateStudentStatus(UUID studentId, UpdateStudentStatusRequest request, UUID updatedBy);
    
    /**
     * Soft delete a student (set status to DELETED)
     */
    void softDeleteStudent(UUID studentId, String reason, UUID deletedBy);
    
    /**
     * Restore a soft-deleted student
     */
    StudentResponse restoreStudent(UUID studentId, UUID restoredBy);
    
    /**
     * Validate student age (must be between 3 and 25 years)
     */
    void validateAge(int age);
    
    /**
     * Validate status transition
     */
    void validateStatusTransition(StudentStatus fromStatus, StudentStatus toStatus);
    
    /**
     * Check if student can be deleted
     */
    boolean canDeleteStudent(UUID studentId);
}
