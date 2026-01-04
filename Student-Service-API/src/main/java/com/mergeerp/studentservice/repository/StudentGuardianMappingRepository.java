package com.mergeerp.studentservice.repository;

import com.mergeerp.studentservice.entity.StudentGuardianMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StudentGuardianMapping entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface StudentGuardianMappingRepository extends JpaRepository<StudentGuardianMapping, UUID> {

    /**
     * Find all guardians for a student
     */
    List<StudentGuardianMapping> findByStudentId(UUID studentId);

    /**
     * Find all students for a guardian
     */
    List<StudentGuardianMapping> findByGuardianId(UUID guardianId);

    /**
     * Find mapping by student and guardian
     */
    Optional<StudentGuardianMapping> findByStudentIdAndGuardianId(UUID studentId, UUID guardianId);

    /**
     * Find primary guardian for a student
     */
    Optional<StudentGuardianMapping> findByStudentIdAndIsPrimaryTrue(UUID studentId);

    /**
     * Find emergency contacts for a student
     */
    List<StudentGuardianMapping> findByStudentIdAndIsEmergencyContactTrue(UUID studentId);

    /**
     * Check if mapping exists
     */
    boolean existsByStudentIdAndGuardianId(UUID studentId, UUID guardianId);

    /**
     * Count guardians for a student
     */
    long countByStudentId(UUID studentId);

    /**
     * Count students for a guardian
     */
    long countByGuardianId(UUID guardianId);

    /**
     * Delete mapping by student and guardian
     */
    void deleteByStudentIdAndGuardianId(UUID studentId, UUID guardianId);

    /**
     * Delete all mappings for a student
     */
    void deleteByStudentId(UUID studentId);

    /**
     * Find student IDs by guardian ID
     */
    @Query("SELECT sgm.student.id FROM StudentGuardianMapping sgm WHERE sgm.guardianId = :guardianId")
    List<UUID> findStudentIdsByGuardianId(@Param("guardianId") UUID guardianId);
}
