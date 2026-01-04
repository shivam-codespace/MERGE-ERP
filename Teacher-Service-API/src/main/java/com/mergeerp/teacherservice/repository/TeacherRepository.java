package com.mergeerp.teacherservice.repository;

import com.mergeerp.teacherservice.entity.Teacher;
import com.mergeerp.teacherservice.enums.TeacherStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Teacher Repository - Complete with all query methods
 * 
 * @author MergeERP Team
 * @version 2.0
 */
@Repository
public interface TeacherRepository extends JpaRepository<Teacher, UUID> {

    // ========== Basic Finders ==========
    Optional<Teacher> findByEmail(String email);

    Optional<Teacher> findByPhone(String phone);

    Optional<Teacher> findByTeacherCode(String teacherCode);

    Optional<Teacher> findByEmployeeId(String employeeId);

    Optional<Teacher> findByAadharNumber(String aadharNumber);

    Optional<Teacher> findByPanNumber(String panNumber);

    Optional<Teacher> findByUserId(UUID userId);

    // ========== Existence Checks ==========
    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByTeacherCode(String teacherCode);

    boolean existsByEmployeeId(String employeeId);

    boolean existsByAadharNumber(String aadharNumber);

    boolean existsByPanNumber(String panNumber);

    boolean existsByUserId(UUID userId);

    // ========== List Queries ==========
    Page<Teacher> findAllBySchoolId(UUID schoolId, Pageable pageable);

    Page<Teacher> findAllBySchoolIdAndStatus(UUID schoolId, TeacherStatus status, Pageable pageable);

    Page<Teacher> findAllByStatus(TeacherStatus status, Pageable pageable);

    List<Teacher> findAllBySchoolIdAndStatus(UUID schoolId, TeacherStatus status);

    // ========== Advanced Filtering ==========
    @Query("SELECT t FROM Teacher t WHERE " +
           "(:schoolId IS NULL OR t.schoolId = :schoolId) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:subject IS NULL OR LOWER(t.subjectSpecialization) LIKE LOWER(CONCAT('%', :subject, '%')))")
    Page<Teacher> findTeachersWithFilters(
            @Param("schoolId") UUID schoolId,
            @Param("status") TeacherStatus status,
            @Param("subject") String subject,
            Pageable pageable
    );

    // ========== Search Queries ==========
    @Query("SELECT t FROM Teacher t WHERE " +
           "t.schoolId = :schoolId AND " +
           "(LOWER(t.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.teacherCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.employeeId) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Teacher> searchTeachersBySchool(
            @Param("schoolId") UUID schoolId,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT t FROM Teacher t WHERE " +
           "LOWER(t.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.teacherCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.employeeId) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Teacher> searchAllTeachers(@Param("search") String search, Pageable pageable);

    // ========== Count Queries ==========
    long countBySchoolId(UUID schoolId);

    long countBySchoolIdAndStatus(UUID schoolId, TeacherStatus status);

    long countByStatus(TeacherStatus status);

    // ========== Department & Designation Queries ==========
    List<Teacher> findAllBySchoolIdAndDepartment(UUID schoolId, String department);

    List<Teacher> findAllBySchoolIdAndDesignation(UUID schoolId, String designation);

    long countBySchoolIdAndDepartment(UUID schoolId, String department);

    long countBySchoolIdAndDesignation(UUID schoolId, String designation);

    // ========== Subject Specialization Queries ==========
    @Query("SELECT t FROM Teacher t WHERE t.schoolId = :schoolId AND " +
           "LOWER(t.subjectSpecialization) LIKE LOWER(CONCAT('%', :subject, '%'))")
    List<Teacher> findTeachersBySubject(
            @Param("schoolId") UUID schoolId,
            @Param("subject") String subject
    );

    // ========== Active Teachers ==========
    @Query("SELECT t FROM Teacher t WHERE t.schoolId = :schoolId AND t.status = 'ACTIVE'")
    List<Teacher> findActiveTeachersBySchool(@Param("schoolId") UUID schoolId);

    @Query("SELECT COUNT(t) FROM Teacher t WHERE t.schoolId = :schoolId AND t.status = 'ACTIVE'")
    long countActiveTeachersBySchool(@Param("schoolId") UUID schoolId);
}
