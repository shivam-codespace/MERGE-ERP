package com.mergeerp.schoolservice.service.impl;

import com.mergeerp.schoolservice.dto.request.AssignSchoolAdminRequest;
import com.mergeerp.schoolservice.dto.response.SchoolAdminMappingResponse;
import com.mergeerp.schoolservice.entity.School;
import com.mergeerp.schoolservice.entity.SchoolAdminMapping;
import com.mergeerp.schoolservice.enums.MappingStatus;
import com.mergeerp.schoolservice.exception.SchoolNotFoundException;
import com.mergeerp.schoolservice.repository.SchoolAdminMappingRepository;
import com.mergeerp.schoolservice.repository.SchoolRepository;
import com.mergeerp.schoolservice.service.SchoolAdminMappingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of School Admin Mapping Service
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SchoolAdminMappingServiceImpl implements SchoolAdminMappingService {
    
    private final SchoolAdminMappingRepository mappingRepository;
    private final SchoolRepository schoolRepository;
    
    @Override
    public SchoolAdminMappingResponse assignAdmin(UUID schoolId, AssignSchoolAdminRequest request, UUID assignedBy) {
        log.info("Assigning admin {} to school: {}", request.getAdminUserId(), schoolId);
        
        // 1. Validate school exists
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + schoolId));
        
        // 2. Find current active admin (Business Rule: Only ONE active admin per school)
        Optional<SchoolAdminMapping> currentAdmin = mappingRepository.findActiveBySchoolId(schoolId);
        
        // 3. Deactivate current admin if exists
        if (currentAdmin.isPresent()) {
            SchoolAdminMapping current = currentAdmin.get();
            current.setStatus(MappingStatus.INACTIVE);
            current.setDeactivatedAt(Instant.now());
            current.setDeactivatedBy(assignedBy);
            mappingRepository.save(current);
            log.info("Deactivated previous admin: {}", current.getAdminUserId());
        }
        
        // 4. Create new active mapping
        SchoolAdminMapping mapping = SchoolAdminMapping.builder()
            .schoolId(schoolId)
            .adminUserId(request.getAdminUserId())
            .status(MappingStatus.ACTIVE)
            .assignedBy(assignedBy)
            .assignedAt(Instant.now())
            .remarks(request.getRemarks())
            .build();
        
        mapping = mappingRepository.save(mapping);
        
        log.info("Admin assigned successfully: {}", mapping.getId());
        
        return mapToResponse(mapping, school.getSchoolName());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SchoolAdminMappingResponse> getActiveAdmin(UUID schoolId) {
        log.info("Fetching active admin for school: {}", schoolId);
        
        Optional<SchoolAdminMapping> mapping = mappingRepository.findActiveBySchoolId(schoolId);
        
        if (mapping.isPresent()) {
            School school = schoolRepository.findById(schoolId).orElse(null);
            String schoolName = school != null ? school.getSchoolName() : null;
            return Optional.of(mapToResponse(mapping.get(), schoolName));
        }
        
        return Optional.empty();
    }
    
    @Override
    public void removeAdmin(UUID schoolId, UUID removedBy) {
        log.info("Removing admin for school: {}", schoolId);
        
        // 1. Find current active admin
        Optional<SchoolAdminMapping> currentAdmin = mappingRepository.findActiveBySchoolId(schoolId);
        
        if (currentAdmin.isEmpty()) {
            throw new IllegalStateException("No active admin found for school: " + schoolId);
        }
        
        // 2. Deactivate admin
        SchoolAdminMapping mapping = currentAdmin.get();
        mapping.setStatus(MappingStatus.INACTIVE);
        mapping.setDeactivatedAt(Instant.now());
        mapping.setDeactivatedBy(removedBy);
        mappingRepository.save(mapping);
        
        log.info("Admin removed successfully for school: {}", schoolId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SchoolAdminMappingResponse> getAdminHistory(UUID schoolId) {
        log.info("Fetching admin history for school: {}", schoolId);
        
        List<SchoolAdminMapping> mappings = mappingRepository.findBySchoolIdOrderByAssignedAtDesc(schoolId);
        
        School school = schoolRepository.findById(schoolId).orElse(null);
        String schoolName = school != null ? school.getSchoolName() : null;
        
        return mappings.stream()
            .map(m -> mapToResponse(m, schoolName))
            .collect(Collectors.toList());
    }
    
    /**
     * Map entity to response DTO
     */
    private SchoolAdminMappingResponse mapToResponse(SchoolAdminMapping mapping, String schoolName) {
        return SchoolAdminMappingResponse.builder()
            .id(mapping.getId())
            .schoolId(mapping.getSchoolId())
            .adminUserId(mapping.getAdminUserId())
            .status(mapping.getStatus())
            .assignedBy(mapping.getAssignedBy())
            .assignedAt(mapping.getAssignedAt())
            .deactivatedAt(mapping.getDeactivatedAt())
            .deactivatedBy(mapping.getDeactivatedBy())
            .remarks(mapping.getRemarks())
            .schoolName(schoolName)
            .build();
    }
}
