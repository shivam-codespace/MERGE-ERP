package com.mergeerp.schoolservice.repository;

import com.mergeerp.schoolservice.entity.SchoolClass;
import com.mergeerp.schoolservice.enums.ClassStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SchoolClass entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface ClassRepository extends JpaRepository<SchoolClass, UUID> {
    
    /**
     * Find all classes for a school and academic year
     */
    List<SchoolClass> findBySchoolIdAndAcademicYearId(UUID schoolId, UUID academicYearId);
    
    /**
     * Find all classes for an academic year
     */
    List<SchoolClass> findByAcademicYearId(UUID academicYearId);
    
    /**
     * Find classes by school, ordered by orderIndex
     */
    @Query("SELECT c FROM SchoolClass c WHERE c.schoolId = :schoolId ORDER BY c.orderIndex ASC")
    List<SchoolClass> findBySchoolIdOrderByOrderIndex(@Param("schoolId") UUID schoolId);
    
    /**
     * Find classes by school and academic year, ordered by orderIndex
     */
    @Query("SELECT c FROM SchoolClass c WHERE c.schoolId = :schoolId AND c.academicYearId = :academicYearId ORDER BY c.orderIndex ASC")
    List<SchoolClass> findBySchoolIdAndAcademicYearIdOrderByOrderIndex(
            @Param("schoolId") UUID schoolId, 
            @Param("academicYearId") UUID academicYearId);
    
    /**
     * Check if class name exists for school and academic year
     * Business Rule: Unique class name per academic year per school
     */
    boolean existsBySchoolIdAndAcademicYearIdAndClassName(
            UUID schoolId, UUID academicYearId, String className);
    
    /**
     * Find class by school, academic year, and class name
     */
    Optional<SchoolClass> findBySchoolIdAndAcademicYearIdAndClassName(
            UUID schoolId, UUID academicYearId, String className);
    
    /**
     * Find classes by school and status
     */
    List<SchoolClass> findBySchoolIdAndStatus(UUID schoolId, ClassStatus status);
    
    /**
     * Count classes by school
     */
    long countBySchoolId(UUID schoolId);
    
    /**
     * Count classes by academic year
     */
    long countByAcademicYearId(UUID academicYearId);
}
