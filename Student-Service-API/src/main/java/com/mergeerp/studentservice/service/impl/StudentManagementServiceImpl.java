package com.mergeerp.studentservice.service.impl;

import com.mergeerp.studentservice.dto.request.UpdateStudentStatusRequest;
import com.mergeerp.studentservice.dto.response.StudentResponse;
import com.mergeerp.studentservice.entity.StudentProfile;
import com.mergeerp.studentservice.entity.StudentStatusHistory;
import com.mergeerp.studentservice.enums.StudentStatus;
import com.mergeerp.studentservice.exception.InvalidAgeException;
import com.mergeerp.studentservice.exception.InvalidStatusTransitionException;
import com.mergeerp.studentservice.exception.ResourceNotFoundException;
import com.mergeerp.studentservice.mapper.StudentMapper;
import com.mergeerp.studentservice.repository.StudentProfileRepository;
import com.mergeerp.studentservice.repository.StudentStatusHistoryRepository;
import com.mergeerp.studentservice.service.StudentManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Student Management Service Implementation
 * Implements business logic for student management
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentManagementServiceImpl implements StudentManagementService {

    private final StudentProfileRepository studentRepository;
    private final StudentStatusHistoryRepository statusHistoryRepository;
    private final StudentMapper studentMapper;

    @Override
    public String generateAdmissionNumber(UUID schoolId) {
        log.info("Generating admission number for school: {}", schoolId);
        
        // Get current year
        int currentYear = LocalDate.now().getYear();
        
        // Get school code (simplified - in real implementation, fetch from School service)
        String schoolCode = "SCH001";
        
        // Get next sequence number for this school and year
        String prefix = schoolCode + "-" + currentYear + "-";
        long count = studentRepository.countBySchoolIdAndAcademicYear(
            schoolId, 
            currentYear + "-" + (currentYear + 1)
        );
        
        // Format: SCH001-2024-0001
        String admissionNumber = String.format("%s%04d", prefix, count + 1);
        
        log.info("Generated admission number: {}", admissionNumber);
        return admissionNumber;
    }

    @Override
    public String assignRollNumber(UUID classId, UUID sectionId) {
        log.info("Assigning roll number for class: {}, section: {}", classId, sectionId);
        
        // Get max roll number in this class-section
        Integer maxRollNumber = studentRepository.findMaxRollNumberByClassIdAndSectionId(classId, sectionId);
        
        // Assign next roll number
        int nextRollNumber = (maxRollNumber != null ? maxRollNumber : 0) + 1;
        String rollNumber = String.format("%03d", nextRollNumber);
        
        log.info("Assigned roll number: {}", rollNumber);
        return rollNumber;
    }

    @Override
    @Transactional
    public StudentResponse updateStudentStatus(
            UUID studentId, 
            UpdateStudentStatusRequest request, 
            UUID updatedBy) {
        
        log.info("Updating status for student: {} to {}", studentId, request.getStatus());
        
        // Find student
        StudentProfile student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        
        // Validate status transition
        validateStatusTransition(student.getStatus(), request.getStatus());
        
        // Store old status
        StudentStatus oldStatus = student.getStatus();
        
        // Update status
        student.setStatus(request.getStatus());
        student.setUpdatedBy(updatedBy);
        student.setUpdatedAt(Instant.now());
        
        // If deleting, set deleted fields
        if (request.getStatus() == StudentStatus.DELETED) {
            student.setDeletedAt(Instant.now());
            student.setDeletedBy(updatedBy);
        }
        
        // Save student
        student = studentRepository.save(student);
        
        // Create status history entry
        StudentStatusHistory history = StudentStatusHistory.builder()
            .student(student)
            .fromStatus(oldStatus)
            .toStatus(request.getStatus())
            .reason(request.getReason())
            .remarks(request.getRemarks())
            .changedBy(updatedBy)
            .build();
        
        statusHistoryRepository.save(history);
        
        log.info("Student status updated successfully");
        
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    public void softDeleteStudent(UUID studentId, String reason, UUID deletedBy) {
        log.info("Soft deleting student: {}", studentId);
        
        // Find student
        StudentProfile student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        
        // Validate not already deleted
        if (student.getStatus() == StudentStatus.DELETED) {
            throw new IllegalStateException("Student is already deleted");
        }
        
        // Store old status
        StudentStatus oldStatus = student.getStatus();
        
        // Soft delete
        student.setStatus(StudentStatus.DELETED);
        student.setDeletedAt(Instant.now());
        student.setDeletedBy(deletedBy);
        student.setUpdatedBy(deletedBy);
        student.setUpdatedAt(Instant.now());
        
        // Save student
        student = studentRepository.save(student);
        
        // Create status history entry
        StudentStatusHistory history = StudentStatusHistory.builder()
            .student(student)
            .fromStatus(oldStatus)
            .toStatus(StudentStatus.DELETED)
            .reason(reason)
            .changedBy(deletedBy)
            .build();
        
        statusHistoryRepository.save(history);
        
        log.info("Student soft deleted successfully");
    }

    @Override
    @Transactional
    public StudentResponse restoreStudent(UUID studentId, UUID restoredBy) {
        log.info("Restoring student: {}", studentId);
        
        // Find student
        StudentProfile student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        
        // Validate is deleted
        if (student.getStatus() != StudentStatus.DELETED) {
            throw new IllegalStateException("Student is not deleted");
        }
        
        // Restore
        student.setStatus(StudentStatus.ACTIVE);
        student.setDeletedAt(null);
        student.setDeletedBy(null);
        student.setUpdatedBy(restoredBy);
        student.setUpdatedAt(Instant.now());
        
        // Save student
        student = studentRepository.save(student);
        
        // Create status history entry
        StudentStatusHistory history = StudentStatusHistory.builder()
            .student(student)
            .fromStatus(StudentStatus.DELETED)
            .toStatus(StudentStatus.ACTIVE)
            .reason("Student restored")
            .changedBy(restoredBy)
            .build();
        
        statusHistoryRepository.save(history);
        
        log.info("Student restored successfully");
        
        return studentMapper.toResponse(student);
    }

    @Override
    public void validateAge(int age) {
        if (age < 3 || age > 25) {
            throw new InvalidAgeException(
                "Student age must be between 3 and 25 years. Provided age: " + age
            );
        }
    }

    @Override
    public void validateStatusTransition(StudentStatus fromStatus, StudentStatus toStatus) {
        log.debug("Validating status transition from {} to {}", fromStatus, toStatus);
        
        // Same status - no change needed
        if (fromStatus == toStatus) {
            throw new InvalidStatusTransitionException(
                "Student is already in " + toStatus + " status"
            );
        }
        
        // Cannot transition from DELETED to anything except ACTIVE (restore)
        if (fromStatus == StudentStatus.DELETED && toStatus != StudentStatus.ACTIVE) {
            throw new InvalidStatusTransitionException(
                "Cannot transition from DELETED to " + toStatus + ". Use restore operation instead."
            );
        }
        
        // Cannot transition from GRADUATED to anything except DELETED
        if (fromStatus == StudentStatus.GRADUATED && toStatus != StudentStatus.DELETED) {
            throw new InvalidStatusTransitionException(
                "Cannot transition from GRADUATED to " + toStatus
            );
        }
        
        // Cannot transition from TRANSFERRED to anything except DELETED
        if (fromStatus == StudentStatus.TRANSFERRED && toStatus != StudentStatus.DELETED) {
            throw new InvalidStatusTransitionException(
                "Cannot transition from TRANSFERRED to " + toStatus
            );
        }
        
        log.debug("Status transition validated successfully");
    }

    @Override
    public boolean canDeleteStudent(UUID studentId) {
        // Check if student exists
        StudentProfile student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        
        // Cannot delete if already deleted
        if (student.getStatus() == StudentStatus.DELETED) {
            return false;
        }
        
        // Add more business rules as needed
        // For example: check if student has pending fees, active enrollments, etc.
        
        return true;
    }
}
