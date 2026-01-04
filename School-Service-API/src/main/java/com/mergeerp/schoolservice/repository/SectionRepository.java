package com.mergeerp.schoolservice.repository;

import com.mergeerp.schoolservice.entity.Section;
import com.mergeerp.schoolservice.enums.SectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Section entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface SectionRepository extends JpaRepository<Section, UUID> {
    
    /**
     * Find all sections for a class
     */
    List<Section> findByClassId(UUID classId);
    
    /**
     * Find sections by class and status
     */
    List<Section> findByClassIdAndStatus(UUID classId, SectionStatus status);
    
    /**
     * Find sections by in-charge teacher
     */
    List<Section> findByInChargeTeacherId(UUID teacherId);
    
    /**
     * Check if section name exists for a class
     * Business Rule: Unique section name per class
     */
    boolean existsByClassIdAndSectionName(UUID classId, String sectionName);
    
    /**
     * Find section by class and section name
     */
    Optional<Section> findByClassIdAndSectionName(UUID classId, String sectionName);
    
    /**
     * Find sections by status
     */
    List<Section> findByStatus(SectionStatus status);
    
    /**
     * Count sections by class
     */
    long countByClassId(UUID classId);
    
    /**
     * Count sections by class and status
     */
    long countByClassIdAndStatus(UUID classId, SectionStatus status);
    
    /**
     * Find sections where capacity is exceeded
     */
    @Query("SELECT s FROM Section s WHERE s.currentStrength > s.capacity")
    List<Section> findSectionsExceedingCapacity();
    
    /**
     * Find sections with available capacity
     */
    @Query("SELECT s FROM Section s WHERE s.classId = :classId AND s.currentStrength < s.capacity AND s.status = 'ACTIVE'")
    List<Section> findAvailableSectionsByClassId(@Param("classId") UUID classId);
}
