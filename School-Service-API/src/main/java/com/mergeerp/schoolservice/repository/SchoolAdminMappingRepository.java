package com.mergeerp.schoolservice.repository;

import com.mergeerp.schoolservice.entity.SchoolAdminMapping;
import com.mergeerp.schoolservice.enums.MappingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SchoolAdminMapping entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface SchoolAdminMappingRepository extends JpaRepository<SchoolAdminMapping, UUID> {
    
    /**
     * Find all mappings for a school
     */
    List<SchoolAdminMapping> findBySchoolId(UUID schoolId);
    
    /**
     * Find mappings by school and status
     */
    List<SchoolAdminMapping> findBySchoolIdAndStatus(UUID schoolId, MappingStatus status);
    
    /**
     * Find active admin mapping for a school
     * Business Rule: Only ONE active admin per school
     */
    @Query("SELECT sam FROM SchoolAdminMapping sam WHERE sam.schoolId = :schoolId AND sam.status = 'ACTIVE'")
    Optional<SchoolAdminMapping> findActiveBySchoolId(@Param("schoolId") UUID schoolId);
    
    /**
     * Check if active admin exists for a school
     */
    boolean existsBySchoolIdAndStatus(UUID schoolId, MappingStatus status);
    
    /**
     * Find mappings by admin user ID
     */
    List<SchoolAdminMapping> findByAdminUserId(UUID adminUserId);
    
    /**
     * Find active mapping by admin user ID
     */
    @Query("SELECT sam FROM SchoolAdminMapping sam WHERE sam.adminUserId = :adminUserId AND sam.status = 'ACTIVE'")
    Optional<SchoolAdminMapping> findActiveByAdminUserId(@Param("adminUserId") UUID adminUserId);
    
    /**
     * Check if admin user is already assigned to a school
     */
    boolean existsByAdminUserIdAndStatus(UUID adminUserId, MappingStatus status);
    
    /**
     * Find mapping by school and admin user
     */
    Optional<SchoolAdminMapping> findBySchoolIdAndAdminUserId(UUID schoolId, UUID adminUserId);
    
    /**
     * Count active mappings by school
     */
    long countBySchoolIdAndStatus(UUID schoolId, MappingStatus status);
}
