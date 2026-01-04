package com.mergeerp.studentservice.service.impl;

import com.mergeerp.studentservice.dto.request.CreateStudentRequest;
import com.mergeerp.studentservice.dto.request.UpdateStudentRequest;
import com.mergeerp.studentservice.dto.response.PaginatedResponse;
import com.mergeerp.studentservice.dto.response.StudentResponse;
import com.mergeerp.studentservice.entity.StudentProfile;
import com.mergeerp.studentservice.entity.StudentStatusHistory;
import com.mergeerp.studentservice.enums.StudentStatus;
import com.mergeerp.studentservice.exception.*;
import com.mergeerp.studentservice.mapper.StudentMapper;
import com.mergeerp.studentservice.repository.StudentProfileRepository;
import com.mergeerp.studentservice.repository.StudentStatusHistoryRepository;
import com.mergeerp.studentservice.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

/**
 * Enhanced Student Service Implementation
 * Includes business logic for admission number generation, roll number assignment,
 * status management, and comprehensive validation
 * 
 * @author MergeERP Team
 * @version 2.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl implements StudentService {

    private final StudentProfileRepository studentRepository;
    private final StudentStatusHistoryRepository statusHistoryRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        log.info("Creating student: {} {}", request.getFirstName(), request.getLastName());
        
        // ========== VALIDATION ==========
        
        // 1. Validate enrollment number uniqueness
        if (studentRepository.existsByEnrollmentNumber(request.getEnrollmentNumber())) {
            throw new ResourceAlreadyExistsException(
                "Student with enrollment number " + request.getEnrollmentNumber() + " already exists"
            );
        }
        
        // 2. Validate user ID uniqueness
        if (studentRepository.existsByUserId(request.getUserId())) {
            throw new ResourceAlreadyExistsException(
                "Student profile for user ID " + request.getUserId() + " already exists"
            );
        }
        
        // 3. Validate aadhar number uniqueness (if provided)
        if (request.getAadharNumber() != null && 
            studentRepository.existsByAadharNumber(request.getAadharNumber())) {
            throw new ResourceAlreadyExistsException(
                "Student with Aadhar number " + request.getAadharNumber() + " already exists"
            );
        }
        
        // 4. Validate email/phone uniqueness (if provided)
        if (request.getEmail() != null || request.getPhone() != null) {
            studentRepository.findByEmailOrPhone(request.getEmail(), request.getPhone())
                .ifPresent(existing -> {
                    throw new ResourceAlreadyExistsException(
                        "Student with email/phone already exists"
                    );
                });
        }
        
        // 5. Validate age (must be between 3 and 25 years)
        validateAge(request.getDateOfBirth());
        
        // ========== BUSINESS LOGIC ==========
        
        // 1. Generate admission number (format: SCH{schoolId}-{year}-{sequence})
        String admissionNumber = generateAdmissionNumber(request.getSchoolId());
        log.info("Generated admission number: {}", admissionNumber);
        
        // 2. Auto-assign roll number if not provided
        String rollNumber = request.getRollNumber();
        if (rollNumber == null || rollNumber.isEmpty()) {
            rollNumber = generateRollNumber(request.getClassId(), request.getSectionId());
            log.info("Auto-assigned roll number: {}", rollNumber);
        } else {
            // Validate roll number uniqueness in class-section
            if (studentRepository.existsByClassIdAndSectionIdAndRollNumber(
                    request.getClassId(), request.getSectionId(), rollNumber)) {
                throw new ResourceAlreadyExistsException(
                    "Roll number " + rollNumber + " already exists in this class-section"
                );
            }
        }
        
        // 3. Set admission date (default to today if not provided)
        LocalDate admissionDate = request.getAdmissionDate() != null ? 
            request.getAdmissionDate() : LocalDate.now();
        
        // 4. Set academic year (auto-calculate if not provided)
        String academicYear = request.getAcademicYear() != null ? 
            request.getAcademicYear() : getCurrentAcademicYear();
        
        // ========== CREATE STUDENT ==========
        
        StudentProfile student = StudentProfile.builder()
                // System references
                .userId(request.getUserId())
                .admissionNumber(admissionNumber)
                .enrollmentNumber(request.getEnrollmentNumber())
                // Personal information
                .firstName(request.getFirstName())
                .middleName(request.getMiddleName())
                .lastName(request.getLastName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .bloodGroup(request.getBloodGroup())
                .nationality(request.getNationality())
                .religion(request.getReligion())
                .caste(request.getCaste())
                .category(request.getCategory())
                .motherTongue(request.getMotherTongue())
                // Contact information
                .email(request.getEmail())
                .phone(request.getPhone())
                .alternatePhone(request.getAlternatePhone())
                .emergencyContactName(request.getEmergencyContactName())
                .emergencyContactPhone(request.getEmergencyContactPhone())
                .emergencyContactRelation(request.getEmergencyContactRelation())
                // Identity information
                .aadharNumber(request.getAadharNumber())
                .birthCertificateNumber(request.getBirthCertificateNumber())
                // Academic information
                .schoolId(request.getSchoolId())
                .classId(request.getClassId())
                .sectionId(request.getSectionId())
                .rollNumber(rollNumber)
                .admissionDate(admissionDate)
                .academicYear(academicYear)
                .status(StudentStatus.ACTIVE)
                // Previous school information
                .previousSchoolName(request.getPreviousSchoolName())
                .previousClass(request.getPreviousClass())
                .tcNumber(request.getTcNumber())
                .tcDate(request.getTcDate())
                .tcIssuedBy(request.getTcIssuedBy())
                // Medical information
                .medicalConditions(request.getMedicalConditions())
                .allergies(request.getAllergies())
                .medications(request.getMedications())
                .doctorName(request.getDoctorName())
                .doctorPhone(request.getDoctorPhone())
                // Transport information
                .transportRequired(request.getTransportRequired() != null ? request.getTransportRequired() : false)
                .routeId(request.getRouteId())
                .pickupPoint(request.getPickupPoint())
                .dropPoint(request.getDropPoint())
                // Hostel information
                .hostelRequired(request.getHostelRequired() != null ? request.getHostelRequired() : false)
                .hostelId(request.getHostelId())
                .roomNumber(request.getRoomNumber())
                // Fee information
                .feeCategory(request.getFeeCategory())
                .concessionType(request.getConcessionType())
                .concessionAmount(request.getConcessionAmount())
                .concessionPercentage(request.getConcessionPercentage())
                // Additional information
                .remarks(request.getRemarks())
                .photoUrl(request.getPhotoUrl())
                .build();
        
        StudentProfile savedStudent = studentRepository.save(student);
        
        // Create initial status history
        createStatusHistory(savedStudent, null, StudentStatus.ACTIVE, 
            "Student admitted", null);
        
        log.info("Student created successfully - ID: {}, Admission Number: {}", 
            savedStudent.getId(), savedStudent.getAdmissionNumber());
        
        return studentMapper.toResponse(savedStudent);
    }
    
    /**
     * Generate admission number
     * Format: SCH{schoolCode}-{year}-{sequence}
     * Example: SCH001-2024-0001
     */
    private String generateAdmissionNumber(UUID schoolId) {
        // Get current year
        int year = LocalDate.now().getYear();
        
        // Get count of students admitted this year for this school
        long count = studentRepository.countBySchoolIdAndAcademicYear(
            schoolId, year + "-" + (year + 1)
        );
        
        // Generate sequence number (padded to 4 digits)
        String sequence = String.format("%04d", count + 1);
        
        // Extract school code from UUID (first 3 characters)
        String schoolCode = schoolId.toString().substring(0, 3).toUpperCase();
        
        return "SCH" + schoolCode + "-" + year + "-" + sequence;
    }
    
    /**
     * Generate roll number
     * Auto-increment based on existing students in class-section
     * Format: Numeric (001, 002, 003, ...)
     */
    private String generateRollNumber(UUID classId, UUID sectionId) {
        // Find max roll number in class-section
        Integer maxRollNumber = studentRepository.findMaxRollNumberByClassIdAndSectionId(
            classId, sectionId
        );
        
        // If no students exist, start from 1
        int nextRollNumber = (maxRollNumber != null) ? maxRollNumber + 1 : 1;
        
        // Format as 3-digit number (001, 002, etc.)
        return String.format("%03d", nextRollNumber);
    }
    
    /**
     * Validate student age
     * Must be between 3 and 25 years
     */
    private void validateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            throw new InvalidAgeException("Date of birth is required");
        }
        
        LocalDate today = LocalDate.now();
        Period age = Period.between(dateOfBirth, today);
        int years = age.getYears();
        
        if (years < 3) {
            throw new InvalidAgeException(
                "Student must be at least 3 years old. Current age: " + years + " years"
            );
        }
        
        if (years > 25) {
            throw new InvalidAgeException(
                "Student must be at most 25 years old. Current age: " + years + " years"
            );
        }
    }
    
    /**
     * Create status history entry
     */
    private void createStatusHistory(StudentProfile student, StudentStatus fromStatus, 
            StudentStatus toStatus, String reason, UUID changedBy) {
        StudentStatusHistory history = StudentStatusHistory.builder()
                .student(student)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .reason(reason)
                .changedBy(changedBy != null ? changedBy : student.getCreatedBy())
                .build();
        
        statusHistoryRepository.save(history);
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(UUID id, UpdateStudentRequest request) {
        log.info("Updating student with ID: {}", id);
        
        // Find student (excluding deleted)
        StudentProfile student = studentRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        
        // ========== VALIDATION ==========
        
        // 1. Validate enrollment number uniqueness if changed
        if (request.getEnrollmentNumber() != null && 
            !request.getEnrollmentNumber().equals(student.getEnrollmentNumber())) {
            if (studentRepository.existsByEnrollmentNumber(request.getEnrollmentNumber())) {
                throw new ResourceAlreadyExistsException(
                    "Student with enrollment number " + request.getEnrollmentNumber() + " already exists"
                );
            }
            student.setEnrollmentNumber(request.getEnrollmentNumber());
        }
        
        // 2. Validate user ID uniqueness if changed
        if (request.getUserId() != null && !request.getUserId().equals(student.getUserId())) {
            if (studentRepository.existsByUserId(request.getUserId())) {
                throw new ResourceAlreadyExistsException(
                    "Student profile for user ID " + request.getUserId() + " already exists"
                );
            }
            student.setUserId(request.getUserId());
        }
        
        // 3. Validate aadhar number uniqueness if changed
        if (request.getAadharNumber() != null && 
            !request.getAadharNumber().equals(student.getAadharNumber())) {
            if (studentRepository.existsByAadharNumber(request.getAadharNumber())) {
                throw new ResourceAlreadyExistsException(
                    "Student with Aadhar number " + request.getAadharNumber() + " already exists"
                );
            }
            student.setAadharNumber(request.getAadharNumber());
        }
        
        // 4. Validate roll number uniqueness if changed
        if (request.getRollNumber() != null && 
            !request.getRollNumber().equals(student.getRollNumber())) {
            UUID classId = request.getClassId() != null ? request.getClassId() : student.getClassId();
            UUID sectionId = request.getSectionId() != null ? request.getSectionId() : student.getSectionId();
            
            if (studentRepository.existsByClassIdAndSectionIdAndRollNumber(
                    classId, sectionId, request.getRollNumber())) {
                throw new ResourceAlreadyExistsException(
                    "Roll number " + request.getRollNumber() + " already exists in this class-section"
                );
            }
            student.setRollNumber(request.getRollNumber());
        }
        
        // ========== UPDATE FIELDS ==========
        
        // Academic information
        if (request.getClassId() != null) student.setClassId(request.getClassId());
        if (request.getSectionId() != null) student.setSectionId(request.getSectionId());
        if (request.getSchoolId() != null) student.setSchoolId(request.getSchoolId());
        if (request.getAdmissionDate() != null) student.setAdmissionDate(request.getAdmissionDate());
        if (request.getAcademicYear() != null) student.setAcademicYear(request.getAcademicYear());
        
        StudentProfile updatedStudent = studentRepository.save(student);
        log.info("Student updated successfully");
        
        return studentMapper.toResponse(updatedStudent);
    }

    @Override
    public StudentResponse getStudentById(UUID id) {
        log.info("Fetching student with ID: {}", id);
        
        // Find student (excluding deleted)
        StudentProfile student = studentRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        
        return studentMapper.toResponse(student);
    }

    @Override
    public PaginatedResponse<StudentResponse> listStudents(
            int page, int size, UUID classId, UUID schoolId, UUID sectionId) {
        log.info("Listing students with filters - page: {}, size: {}, classId: {}, schoolId: {}, sectionId: {}", 
                page, size, classId, schoolId, sectionId);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        Page<StudentProfile> studentPage = studentRepository.findStudentsWithFilters(
                schoolId, classId, sectionId, null, pageable
        );
        
        Page<StudentResponse> responsePage = studentPage.map(studentMapper::toResponse);
        return PaginatedResponse.from(responsePage);
    }

    @Override
    public PaginatedResponse<StudentResponse> listStudentsByGuardian(
            UUID guardianId, int page, int size) {
        log.info("Listing students for guardian: {}", guardianId);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        // Use guardian mapping query (excludes deleted students)
        Page<StudentProfile> studentPage = studentRepository.findByGuardianId(guardianId, pageable);
        
        Page<StudentResponse> responsePage = studentPage.map(studentMapper::toResponse);
        return PaginatedResponse.from(responsePage);
    }

    @Override
    public PaginatedResponse<StudentResponse> searchStudents(String search, int page, int size) {
        log.info("Searching students with query: {}", search);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<StudentProfile> studentPage = studentRepository.searchStudents(search, pageable);
        
        Page<StudentResponse> responsePage = studentPage.map(studentMapper::toResponse);
        return PaginatedResponse.from(responsePage);
    }

    @Override
    @Transactional
    public void deleteStudent(UUID id) {
        log.info("Soft deleting student with ID: {}", id);
        
        // Find student (excluding already deleted)
        StudentProfile student = studentRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        
        // Soft delete: Set status to DELETED
        StudentStatus previousStatus = student.getStatus();
        student.setStatus(StudentStatus.DELETED);
        student.setDeletedAt(Instant.now());
        // student.setDeletedBy(currentUserId); // TODO: Get from security context
        
        studentRepository.save(student);
        
        // Create status history
        createStatusHistory(student, previousStatus, StudentStatus.DELETED, 
            "Student deleted", null);
        
        log.info("Student soft deleted successfully");
    }

    @Override
    public StudentResponse getStudentByEnrollmentNumber(String enrollmentNumber) {
        log.info("Fetching student by enrollment number: {}", enrollmentNumber);
        
        StudentProfile student = studentRepository.findByEnrollmentNumber(enrollmentNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Student not found with enrollment number: " + enrollmentNumber));
        
        return studentMapper.toResponse(student);
    }

    @Override
    public StudentResponse getStudentByUserId(UUID userId) {
        log.info("Fetching student by user ID: {}", userId);
        
        StudentProfile student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Student not found with user ID: " + userId));
        
        return studentMapper.toResponse(student);
    }

    @Override
    public long getStudentCountBySchool(UUID schoolId) {
        return studentRepository.countBySchoolId(schoolId);
    }

    @Override
    public long getStudentCountByClass(UUID classId) {
        return studentRepository.countByClassId(classId);
    }

    private String getCurrentAcademicYear() {
        int currentYear = LocalDate.now().getYear();
        return currentYear + "-" + (currentYear + 1);
    }
}
