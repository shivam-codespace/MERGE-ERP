package com.mergeerp.schoolservice.service.impl;

import com.mergeerp.schoolservice.dto.request.CreateAcademicYearRequest;
import com.mergeerp.schoolservice.dto.request.UpdateAcademicYearRequest;
import com.mergeerp.schoolservice.dto.response.AcademicYearResponse;
import com.mergeerp.schoolservice.entity.AcademicYear;
import com.mergeerp.schoolservice.entity.School;
import com.mergeerp.schoolservice.enums.AcademicYearStatus;
import com.mergeerp.schoolservice.exception.AcademicYearNotFoundException;
import com.mergeerp.schoolservice.exception.DuplicateAcademicYearException;
import com.mergeerp.schoolservice.exception.InvalidDateRangeException;
import com.mergeerp.schoolservice.exception.SchoolNotFoundException;
import com.mergeerp.schoolservice.repository.AcademicYearRepository;
import com.mergeerp.schoolservice.repository.ClassRepository;
import com.mergeerp.schoolservice.repository.SchoolRepository;
import com.mergeerp.schoolservice.service.AcademicYearService;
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
 * Implementation of Academic Year Service
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AcademicYearServiceImpl implements AcademicYearService {
    
    private final AcademicYearRepository academicYearRepository;
    private final SchoolRepository schoolRepository;
    private final ClassRepository classRepository;
    
    @Override
    public AcademicYearResponse createAcademicYear(UUID schoolId, CreateAcademicYearRequest request, UUID createdBy) {
        log.info("Creating academic year for school: {}", schoolId);
        
        // 1. Validate school exists
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + schoolId));
        
        // 2. Validate dates
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new InvalidDateRangeException("Start date must be before end date");
        }
        
        // 3. Check for duplicate name
        if (academicYearRepository.existsBySchoolIdAndName(schoolId, request.getName())) {
            throw new DuplicateAcademicYearException("Academic year '" + request.getName() + "' already exists for this school");
        }
        
        // 4. Create academic year
        AcademicYear academicYear = AcademicYear.builder()
            .schoolId(schoolId)
            .name(request.getName())
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .description(request.getDescription())
            .status(AcademicYearStatus.INACTIVE)
            .createdBy(createdBy)
            .createdAt(Instant.now())
            .build();
        
        academicYear = academicYearRepository.save(academicYear);
        
        log.info("Academic year created successfully: {}", academicYear.getId());
        
        return mapToResponse(academicYear);
    }
    
    @Override
    public AcademicYearResponse activateAcademicYear(UUID academicYearId, UUID updatedBy) {
        log.info("Activating academic year: {}", academicYearId);
        
        // 1. Find academic year
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new AcademicYearNotFoundException("Academic year not found with ID: " + academicYearId));
        
        // 2. Find current active academic year for school (Business Rule: Only ONE active)
        Optional<AcademicYear> currentActive = academicYearRepository.findActiveBySchoolId(academicYear.getSchoolId());
        
        // 3. Deactivate current active
        if (currentActive.isPresent()) {
            AcademicYear current = currentActive.get();
            current.setStatus(AcademicYearStatus.INACTIVE);
            current.setUpdatedBy(updatedBy);
            current.setUpdatedAt(Instant.now());
            academicYearRepository.save(current);
            log.info("Deactivated previous active academic year: {}", current.getId());
        }
        
        // 4. Activate requested academic year
        academicYear.setStatus(AcademicYearStatus.ACTIVE);
        academicYear.setUpdatedBy(updatedBy);
        academicYear.setUpdatedAt(Instant.now());
        academicYear = academicYearRepository.save(academicYear);
        
        log.info("Academic year activated successfully: {}", academicYear.getId());
        
        return mapToResponse(academicYear);
    }
    
    @Override
    public AcademicYearResponse updateAcademicYear(UUID id, UpdateAcademicYearRequest request, UUID updatedBy) {
        log.info("Updating academic year: {}", id);
        
        // 1. Find academic year
        AcademicYear academicYear = academicYearRepository.findById(id)
            .orElseThrow(() -> new AcademicYearNotFoundException("Academic year not found with ID: " + id));
        
        // 2. Validate dates if both provided
        if (request.getStartDate() != null && request.getEndDate() != null) {
            if (request.getStartDate().isAfter(request.getEndDate())) {
                throw new InvalidDateRangeException("Start date must be before end date");
            }
        }
        
        // 3. Update fields
        if (request.getName() != null) {
            // Check for duplicate name
            if (!request.getName().equals(academicYear.getName()) &&
                academicYearRepository.existsBySchoolIdAndName(academicYear.getSchoolId(), request.getName())) {
                throw new DuplicateAcademicYearException("Academic year '" + request.getName() + "' already exists for this school");
            }
            academicYear.setName(request.getName());
        }
        if (request.getStartDate() != null) {
            academicYear.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            academicYear.setEndDate(request.getEndDate());
        }
        if (request.getDescription() != null) {
            academicYear.setDescription(request.getDescription());
        }
        
        academicYear.setUpdatedBy(updatedBy);
        academicYear.setUpdatedAt(Instant.now());
        academicYear = academicYearRepository.save(academicYear);
        
        log.info("Academic year updated successfully: {}", id);
        
        return mapToResponse(academicYear);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AcademicYearResponse> getAcademicYears(UUID schoolId) {
        log.info("Fetching academic years for school: {}", schoolId);
        
        List<AcademicYear> academicYears = academicYearRepository.findBySchoolIdOrderByStartDateDesc(schoolId);
        
        return academicYears.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public AcademicYearResponse getAcademicYearById(UUID id) {
        log.info("Fetching academic year: {}", id);
        
        AcademicYear academicYear = academicYearRepository.findById(id)
            .orElseThrow(() -> new AcademicYearNotFoundException("Academic year not found with ID: " + id));
        
        return mapToResponse(academicYear);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<AcademicYearResponse> getActiveAcademicYear(UUID schoolId) {
        log.info("Fetching active academic year for school: {}", schoolId);
        
        return academicYearRepository.findActiveBySchoolId(schoolId)
            .map(this::mapToResponse);
    }
    
    @Override
    public void deleteAcademicYear(UUID id) {
        log.info("Deleting academic year: {}", id);
        
        // 1. Find academic year
        AcademicYear academicYear = academicYearRepository.findById(id)
            .orElseThrow(() -> new AcademicYearNotFoundException("Academic year not found with ID: " + id));
        
        // 2. Check for classes (Business Rule: Cannot delete if classes exist)
        long classCount = classRepository.countByAcademicYearId(id);
        if (classCount > 0) {
            throw new IllegalStateException("Cannot delete academic year with existing classes. Delete classes first.");
        }
        
        // 3. Soft delete (set status to ARCHIVED)
        academicYear.setStatus(AcademicYearStatus.ARCHIVED);
        academicYear.setUpdatedAt(Instant.now());
        academicYearRepository.save(academicYear);
        
        log.info("Academic year deleted successfully: {}", id);
    }
    
    /**
     * Map entity to response DTO
     */
    private AcademicYearResponse mapToResponse(AcademicYear academicYear) {
        return AcademicYearResponse.builder()
            .id(academicYear.getId())
            .schoolId(academicYear.getSchoolId())
            .name(academicYear.getName())
            .startDate(academicYear.getStartDate())
            .endDate(academicYear.getEndDate())
            .status(academicYear.getStatus())
            .description(academicYear.getDescription())
            .createdBy(academicYear.getCreatedBy())
            .updatedBy(academicYear.getUpdatedBy())
            .createdAt(academicYear.getCreatedAt())
            .updatedAt(academicYear.getUpdatedAt())
            .build();
    }
}
