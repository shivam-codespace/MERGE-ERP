package com.mergeerp.schoolservice.repository;

import com.mergeerp.schoolservice.entity.AcademicYear;
import com.mergeerp.schoolservice.enums.AcademicYearStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AcademicYear entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYear, UUID> {
    
    /**
     * Find all academic years for a school
     */
    List<AcademicYear> findBySchoolId(UUID schoolId);
    
    /**
     * Find academic years by school and status
     */
    List<AcademicYear> findBySchoolIdAndStatus(UUID schoolId, AcademicYearStatus status);
    
    /**
     * Find active academic year for a school
     * Business Rule: Only ONE active academic year per school
     */
    @Query("SELECT ay FROM AcademicYear ay WHERE ay.schoolId = :schoolId AND ay.status = 'ACTIVE'")
    Optional<AcademicYear> findActiveBySchoolId(@Param("schoolId") UUID schoolId);
    
    /**
     * Check if active academic year exists for a school
     */
    boolean existsBySchoolIdAndStatus(UUID schoolId, AcademicYearStatus status);
    
    /**
     * Find academic year by school and name
     */
    Optional<AcademicYear> findBySchoolIdAndName(UUID schoolId, String name);
    
    /**
     * Check if academic year name exists for a school
     */
    boolean existsBySchoolIdAndName(UUID schoolId, String name);
    
    /**
     * Count academic years by school
     */
    long countBySchoolId(UUID schoolId);
    
    /**
     * Count academic years by school and status
     */
    long countBySchoolIdAndStatus(UUID schoolId, AcademicYearStatus status);
}
