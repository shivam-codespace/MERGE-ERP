package com.mergeerp.notificationservice.repository;

import com.mergeerp.notificationservice.entity.NotificationTemplate;
import com.mergeerp.notificationservice.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for NotificationTemplate entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, UUID> {
    
    /**
     * Find template by unique template code
     */
    Optional<NotificationTemplate> findByTemplateCode(String templateCode);
    
    /**
     * Find active templates by school ID (tenant-scoped)
     */
    Page<NotificationTemplate> findBySchoolIdAndIsActive(
            UUID schoolId, 
            Boolean isActive, 
            Pageable pageable);
    
    /**
     * Find global templates (schoolId is null)
     */
    Page<NotificationTemplate> findBySchoolIdIsNullAndIsActive(
            Boolean isActive, 
            Pageable pageable);
    
    /**
     * Find templates by type
     */
    Page<NotificationTemplate> findByType(NotificationType type, Pageable pageable);
    
    /**
     * Find active template by ID
     */
    Optional<NotificationTemplate> findByIdAndIsActive(UUID id, Boolean isActive);
    
    /**
     * Find template by code and school ID (tenant-scoped)
     */
    Optional<NotificationTemplate> findByTemplateCodeAndSchoolId(
            String templateCode, 
            UUID schoolId);
    
    /**
     * Find template by code (global or school-specific)
     * Priority: school-specific > global
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateCode = :templateCode " +
           "AND (t.schoolId = :schoolId OR t.schoolId IS NULL) " +
           "AND t.isActive = true " +
           "ORDER BY t.schoolId DESC NULLS LAST")
    Optional<NotificationTemplate> findBestMatchingTemplate(
            @Param("templateCode") String templateCode,
            @Param("schoolId") UUID schoolId);
    
    /**
     * Find templates by school ID and type
     */
    Page<NotificationTemplate> findBySchoolIdAndType(
            UUID schoolId, 
            NotificationType type, 
            Pageable pageable);
    
    /**
     * Find all active templates
     */
    Page<NotificationTemplate> findByIsActive(Boolean isActive, Pageable pageable);
    
    /**
     * Check if template code exists
     */
    boolean existsByTemplateCode(String templateCode);
    
    /**
     * Check if template code exists for school (excluding specific ID)
     */
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM NotificationTemplate t " +
           "WHERE t.templateCode = :templateCode AND t.schoolId = :schoolId AND t.id != :excludeId")
    boolean existsByTemplateCodeAndSchoolIdExcludingId(
            @Param("templateCode") String templateCode,
            @Param("schoolId") UUID schoolId,
            @Param("excludeId") UUID excludeId);
}
