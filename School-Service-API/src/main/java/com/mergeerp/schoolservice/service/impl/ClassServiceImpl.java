package com.mergeerp.schoolservice.service.impl;

import com.mergeerp.schoolservice.dto.request.CreateClassRequest;
import com.mergeerp.schoolservice.dto.request.UpdateClassRequest;
import com.mergeerp.schoolservice.dto.response.ClassResponse;
import com.mergeerp.schoolservice.entity.AcademicYear;
import com.mergeerp.schoolservice.entity.SchoolClass;
import com.mergeerp.schoolservice.enums.ClassStatus;
import com.mergeerp.schoolservice.exception.AcademicYearNotFoundException;
import com.mergeerp.schoolservice.exception.ClassNotFoundException;
import com.mergeerp.schoolservice.exception.DuplicateClassNameException;
import com.mergeerp.schoolservice.exception.UnauthorizedAccessException;
import com.mergeerp.schoolservice.repository.AcademicYearRepository;
import com.mergeerp.schoolservice.repository.ClassRepository;
import com.mergeerp.schoolservice.repository.SectionRepository;
import com.mergeerp.schoolservice.service.ClassService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of Class Service
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ClassServiceImpl implements ClassService {
    
    private final ClassRepository classRepository;
    private final AcademicYearRepository academicYearRepository;
    private final SectionRepository sectionRepository;
    
    @Override
    public ClassResponse createClass(UUID schoolId, CreateClassRequest request, UUID createdBy) {
        log.info("Creating class for school: {}", schoolId);
        
        // 1. Validate academic year exists and belongs to school
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
            .orElseThrow(() -> new AcademicYearNotFoundException("Academic year not found with ID: " + request.getAcademicYearId()));
        
        if (!academicYear.getSchoolId().equals(schoolId)) {
            throw new UnauthorizedAccessException("Academic year does not belong to this school");
        }
        
        // 2. Check for duplicate class name (Business Rule: Unique per academic year)
        if (classRepository.existsBySchoolIdAndAcademicYearIdAndClassName(
                schoolId, request.getAcademicYearId(), request.getClassName())) {
            throw new DuplicateClassNameException("Class '" + request.getClassName() + "' already exists for this academic year");
        }
        
        // 3. Create class
        SchoolClass schoolClass = SchoolClass.builder()
            .schoolId(schoolId)
            .academicYearId(request.getAcademicYearId())
            .className(request.getClassName())
            .orderIndex(request.getOrderIndex())
            .description(request.getDescription())
            .status(ClassStatus.ACTIVE)
            .createdBy(createdBy)
            .createdAt(Instant.now())
            .build();
        
        schoolClass = classRepository.save(schoolClass);
        
        log.info("Class created successfully: {}", schoolClass.getId());
        
        return mapToResponse(schoolClass, academicYear.getName());
    }
    
    @Override
    public ClassResponse updateClass(UUID id, UpdateClassRequest request, UUID updatedBy) {
        log.info("Updating class: {}", id);
        
        // 1. Find class
        SchoolClass schoolClass = classRepository.findById(id)
            .orElseThrow(() -> new ClassNotFoundException("Class not found with ID: " + id));
        
        // 2. Update fields
        if (request.getClassName() != null) {
            // Check for duplicate name
            if (!request.getClassName().equals(schoolClass.getClassName()) &&
                classRepository.existsBySchoolIdAndAcademicYearIdAndClassName(
                    schoolClass.getSchoolId(), schoolClass.getAcademicYearId(), request.getClassName())) {
                throw new DuplicateClassNameException("Class '" + request.getClassName() + "' already exists for this academic year");
            }
            schoolClass.setClassName(request.getClassName());
        }
        if (request.getOrderIndex() != null) {
            schoolClass.setOrderIndex(request.getOrderIndex());
        }
        if (request.getDescription() != null) {
            schoolClass.setDescription(request.getDescription());
        }
        
        schoolClass.setUpdatedBy(updatedBy);
        schoolClass.setUpdatedAt(Instant.now());
        schoolClass = classRepository.save(schoolClass);
        
        log.info("Class updated successfully: {}", id);
        
        // Get academic year name
        AcademicYear academicYear = academicYearRepository.findById(schoolClass.getAcademicYearId())
            .orElse(null);
        String academicYearName = academicYear != null ? academicYear.getName() : null;
        
        return mapToResponse(schoolClass, academicYearName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ClassResponse> getClasses(UUID schoolId, UUID academicYearId) {
        log.info("Fetching classes for school: {} and academic year: {}", schoolId, academicYearId);
        
        List<SchoolClass> classes = classRepository.findBySchoolIdAndAcademicYearIdOrderByOrderIndex(schoolId, academicYearId);
        
        // Get academic year name
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElse(null);
        String academicYearName = academicYear != null ? academicYear.getName() : null;
        
        return classes.stream()
            .map(c -> mapToResponse(c, academicYearName))
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public ClassResponse getClassById(UUID id) {
        log.info("Fetching class: {}", id);
        
        SchoolClass schoolClass = classRepository.findById(id)
            .orElseThrow(() -> new ClassNotFoundException("Class not found with ID: " + id));
        
        // Get academic year name
        AcademicYear academicYear = academicYearRepository.findById(schoolClass.getAcademicYearId())
            .orElse(null);
        String academicYearName = academicYear != null ? academicYear.getName() : null;
        
        return mapToResponse(schoolClass, academicYearName);
    }
    
    @Override
    public void deleteClass(UUID id) {
        log.info("Deleting class: {}", id);
        
        // 1. Find class
        SchoolClass schoolClass = classRepository.findById(id)
            .orElseThrow(() -> new ClassNotFoundException("Class not found with ID: " + id));
        
        // 2. Check for sections (Business Rule: Cannot delete if sections exist)
        long sectionCount = sectionRepository.countByClassId(id);
        if (sectionCount > 0) {
            throw new IllegalStateException("Cannot delete class with existing sections. Delete sections first.");
        }
        
        // 3. Soft delete (set status to ARCHIVED)
        schoolClass.setStatus(ClassStatus.ARCHIVED);
        schoolClass.setUpdatedAt(Instant.now());
        classRepository.save(schoolClass);
        
        log.info("Class deleted successfully: {}", id);
    }
    
    /**
     * Map entity to response DTO
     */
    private ClassResponse mapToResponse(SchoolClass schoolClass, String academicYearName) {
        return ClassResponse.builder()
            .id(schoolClass.getId())
            .schoolId(schoolClass.getSchoolId())
            .academicYearId(schoolClass.getAcademicYearId())
            .className(schoolClass.getClassName())
            .orderIndex(schoolClass.getOrderIndex())
            .status(schoolClass.getStatus())
            .description(schoolClass.getDescription())
            .createdBy(schoolClass.getCreatedBy())
            .updatedBy(schoolClass.getUpdatedBy())
            .createdAt(schoolClass.getCreatedAt())
            .updatedAt(schoolClass.getUpdatedAt())
            .academicYearName(academicYearName)
            .build();
    }
}
