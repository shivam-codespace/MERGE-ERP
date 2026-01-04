package com.mergeerp.parentservice.repository;

import com.mergeerp.parentservice.entity.ParentStudentMapping;
import com.mergeerp.parentservice.enums.MappingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ParentStudentMapping entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface ParentStudentMappingRepository extends JpaRepository<ParentStudentMapping, ParentStudentMapping.ParentStudentMappingId> {
    
    /**
     * Find all mappings for a parent
     */
    List<ParentStudentMapping> findByParentId(UUID parentId);
    
    /**
     * Find all active mappings for a parent
     */
    List<ParentStudentMapping> findByParentIdAndIsActive(UUID parentId, Boolean isActive);
    
    /**
     * Find all mappings for a student
     */
    List<ParentStudentMapping> findByStudentId(UUID studentId);
    
    /**
     * Find all active mappings for a student
     */
    List<ParentStudentMapping> findByStudentIdAndIsActive(UUID studentId, Boolean isActive);
    
    /**
     * Find specific mapping between parent and student
     */
    Optional<ParentStudentMapping> findByParentIdAndStudentId(UUID parentId, UUID studentId);
    
    /**
     * Find active mapping between parent and student
     */
    Optional<ParentStudentMapping> findByParentIdAndStudentIdAndIsActive(
            UUID parentId, UUID studentId, Boolean isActive);
    
    /**
     * Check if mapping exists between parent and student
     */
    boolean existsByParentIdAndStudentId(UUID parentId, UUID studentId);
    
    /**
     * Check if active mapping exists between parent and student
     */
    boolean existsByParentIdAndStudentIdAndIsActive(
            UUID parentId, UUID studentId, Boolean isActive);
    
    /**
     * Find mappings by mapping type
     */
    List<ParentStudentMapping> findByMappingType(MappingType mappingType);
    
    /**
     * Find mappings by parent ID and mapping type
     */
    List<ParentStudentMapping> findByParentIdAndMappingType(UUID parentId, MappingType mappingType);
    
    /**
     * Find mappings by student ID and mapping type
     */
    List<ParentStudentMapping> findByStudentIdAndMappingType(UUID studentId, MappingType mappingType);
    
    /**
     * Count mappings for a parent
     */
    long countByParentId(UUID parentId);
    
    /**
     * Count active mappings for a parent
     */
    long countByParentIdAndIsActive(UUID parentId, Boolean isActive);
    
    /**
     * Count mappings for a student
     */
    long countByStudentId(UUID studentId);
    
    /**
     * Count active mappings for a student
     */
    long countByStudentIdAndIsActive(UUID studentId, Boolean isActive);
    
    /**
     * Find parents of students in a specific school (for tenant scoping)
     */
    @Query("SELECT psm FROM ParentStudentMapping psm " +
           "JOIN Parent p ON psm.parentId = p.id " +
           "WHERE p.schoolId = :schoolId AND psm.isActive = true")
    List<ParentStudentMapping> findActiveBySchoolId(@Param("schoolId") UUID schoolId);
    
    /**
     * Find all mappings for parents in a specific school
     */
    @Query("SELECT psm FROM ParentStudentMapping psm " +
           "JOIN Parent p ON psm.parentId = p.id " +
           "WHERE p.schoolId = :schoolId")
    List<ParentStudentMapping> findBySchoolId(@Param("schoolId") UUID schoolId);
    
    /**
     * Delete all mappings for a parent (for soft delete)
     */
    @Modifying
    @Query("UPDATE ParentStudentMapping psm SET psm.isActive = false " +
           "WHERE psm.parentId = :parentId")
    void deactivateAllMappingsForParent(@Param("parentId") UUID parentId);
    
    /**
     * Delete all mappings for a student (when student is deleted)
     */
    @Modifying
    @Query("UPDATE ParentStudentMapping psm SET psm.isActive = false " +
           "WHERE psm.studentId = :studentId")
    void deactivateAllMappingsForStudent(@Param("studentId") UUID studentId);
}
