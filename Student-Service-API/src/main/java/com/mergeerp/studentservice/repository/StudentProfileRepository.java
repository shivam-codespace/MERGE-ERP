package com.mergeerp.studentservice.repository;

import com.mergeerp.studentservice.entity.StudentProfile;
import com.mergeerp.studentservice.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StudentProfile entity
 * Enhanced with comprehensive query methods and soft delete support
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {

    // ========== Basic Finders ==========
    
    Optional<StudentProfile> findByEnrollmentNumber(String enrollmentNumber);

    boolean existsByEnrollmentNumber(String enrollmentNumber);

    Optional<StudentProfile> findByAdmissionNumber(String admissionNumber);

    boolean existsByAdmissionNumber(String admissionNumber);

    Optional<StudentProfile> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    Optional<StudentProfile> findByAadharNumber(String aadharNumber);

    boolean existsByAadharNumber(String aadharNumber);

    Optional<StudentProfile> findByEmailOrPhone(String email, String phone);

    // ========== Status-Based Queries (Soft Delete Support) ==========
    
    /**
     * Find by ID excluding deleted students
     */
    @Query("SELECT s FROM StudentProfile s WHERE s.id = :id AND s.status != 'DELETED'")
    Optional<StudentProfile> findByIdAndNotDeleted(@Param("id") UUID id);

    /**
     * Find all by status
     */
    Page<StudentProfile> findByStatus(StudentStatus status, Pageable pageable);

    /**
     * Find all excluding deleted
     */
    @Query("SELECT s FROM StudentProfile s WHERE s.status != 'DELETED'")
    Page<StudentProfile> findAllNotDeleted(Pageable pageable);

    // ========== School-Based Queries ==========
    
    Page<StudentProfile> findAllBySchoolId(UUID schoolId, Pageable pageable);

    @Query("SELECT s FROM StudentProfile s WHERE s.schoolId = :schoolId AND s.status != 'DELETED'")
    Page<StudentProfile> findAllBySchoolIdAndNotDeleted(@Param("schoolId") UUID schoolId, Pageable pageable);

    Page<StudentProfile> findAllBySchoolIdAndStatus(UUID schoolId, StudentStatus status, Pageable pageable);

    long countBySchoolId(UUID schoolId);

    long countBySchoolIdAndStatus(UUID schoolId, StudentStatus status);

    // ========== Class-Based Queries ==========
    
    Page<StudentProfile> findAllByClassId(UUID classId, Pageable pageable);

    @Query("SELECT s FROM StudentProfile s WHERE s.classId = :classId AND s.status != 'DELETED'")
    Page<StudentProfile> findAllByClassIdAndNotDeleted(@Param("classId") UUID classId, Pageable pageable);

    Page<StudentProfile> findAllByClassIdAndStatus(UUID classId, StudentStatus status, Pageable pageable);

    long countByClassId(UUID classId);

    long countByClassIdAndStatus(UUID classId, StudentStatus status);

    // ========== Section-Based Queries ==========
    
    Page<StudentProfile> findAllBySectionId(UUID sectionId, Pageable pageable);

    @Query("SELECT s FROM StudentProfile s WHERE s.sectionId = :sectionId AND s.status != 'DELETED'")
    Page<StudentProfile> findAllBySectionIdAndNotDeleted(@Param("sectionId") UUID sectionId, Pageable pageable);

    long countBySectionId(UUID sectionId);

    long countBySectionIdAndStatus(UUID sectionId, StudentStatus status);

    // ========== Class-Section Queries ==========
    
    Page<StudentProfile> findAllByClassIdAndSectionId(UUID classId, UUID sectionId, Pageable pageable);

    @Query("SELECT s FROM StudentProfile s WHERE s.classId = :classId AND s.sectionId = :sectionId AND s.status != 'DELETED'")
    Page<StudentProfile> findAllByClassIdAndSectionIdAndNotDeleted(
            @Param("classId") UUID classId,
            @Param("sectionId") UUID sectionId,
            Pageable pageable
    );

    long countByClassIdAndSectionId(UUID classId, UUID sectionId);

    long countByClassIdAndSectionIdAndStatus(UUID classId, UUID sectionId, StudentStatus status);

    /**
     * Check if roll number exists in class-section
     */
    boolean existsByClassIdAndSectionIdAndRollNumber(UUID classId, UUID sectionId, String rollNumber);

    /**
     * Find next available roll number in class-section
     */
    @Query("SELECT MAX(CAST(s.rollNumber AS int)) FROM StudentProfile s WHERE s.classId = :classId AND s.sectionId = :sectionId AND s.status != 'DELETED'")
    Integer findMaxRollNumberByClassIdAndSectionId(@Param("classId") UUID classId, @Param("sectionId") UUID sectionId);

    // ========== School-Class Queries ==========
    
    Page<StudentProfile> findAllBySchoolIdAndClassId(UUID schoolId, UUID classId, Pageable pageable);

    @Query("SELECT s FROM StudentProfile s WHERE s.schoolId = :schoolId AND s.classId = :classId AND s.status != 'DELETED'")
    Page<StudentProfile> findAllBySchoolIdAndClassIdAndNotDeleted(
            @Param("schoolId") UUID schoolId,
            @Param("classId") UUID classId,
            Pageable pageable
    );

    // ========== Academic Year Queries ==========
    
    Page<StudentProfile> findAllByAcademicYear(String academicYear, Pageable pageable);

    Page<StudentProfile> findAllBySchoolIdAndAcademicYear(UUID schoolId, String academicYear, Pageable pageable);

    long countByAcademicYear(String academicYear);

    long countBySchoolIdAndAcademicYear(UUID schoolId, String academicYear);

    // ========== Admission Date Queries ==========
    
    Page<StudentProfile> findAllByAdmissionDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    long countByAdmissionDateBetween(LocalDate startDate, LocalDate endDate);

    // ========== Advanced Filters ==========
    
    /**
     * Find students with multiple filters (excluding deleted)
     */
    @Query("SELECT s FROM StudentProfile s WHERE " +
           "(:schoolId IS NULL OR s.schoolId = :schoolId) AND " +
           "(:classId IS NULL OR s.classId = :classId) AND " +
           "(:sectionId IS NULL OR s.sectionId = :sectionId) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:academicYear IS NULL OR s.academicYear = :academicYear) AND " +
           "s.status != 'DELETED'")
    Page<StudentProfile> findStudentsWithFilters(
            @Param("schoolId") UUID schoolId,
            @Param("classId") UUID classId,
            @Param("sectionId") UUID sectionId,
            @Param("status") StudentStatus status,
            @Param("academicYear") String academicYear,
            Pageable pageable
    );

    // ========== Search Queries ==========
    
    /**
     * Search students by name, enrollment, roll number, email, phone (excluding deleted)
     */
    @Query("SELECT s FROM StudentProfile s WHERE " +
           "(LOWER(s.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.enrollmentNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.admissionNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.aadharNumber) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "s.status != 'DELETED'")
    Page<StudentProfile> searchStudents(@Param("search") String search, Pageable pageable);

    /**
     * Search students by name only
     */
    @Query("SELECT s FROM StudentProfile s WHERE " +
           "(LOWER(s.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "s.status != 'DELETED'")
    Page<StudentProfile> searchByName(@Param("name") String name, Pageable pageable);

    // ========== Guardian Queries ==========
    
    /**
     * Find students by guardian (via guardian mappings)
     */
    @Query("SELECT s FROM StudentProfile s JOIN s.guardianMappings gm WHERE gm.guardianId = :guardianId AND s.status != 'DELETED'")
    Page<StudentProfile> findByGuardianId(@Param("guardianId") UUID guardianId, Pageable pageable);

    /**
     * Count students by guardian
     */
    @Query("SELECT COUNT(s) FROM StudentProfile s JOIN s.guardianMappings gm WHERE gm.guardianId = :guardianId AND s.status != 'DELETED'")
    long countByGuardianId(@Param("guardianId") UUID guardianId);

    // ========== Deleted Students Queries ==========
    
    /**
     * Find all deleted students
     */
    Page<StudentProfile> findByStatus(Pageable pageable);

    /**
     * Find deleted students by school
     */
    Page<StudentProfile> findBySchoolIdAndStatus(UUID schoolId, StudentStatus status, Pageable pageable);
}
