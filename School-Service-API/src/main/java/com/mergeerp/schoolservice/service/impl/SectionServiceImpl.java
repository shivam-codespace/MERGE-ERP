package com.mergeerp.schoolservice.service.impl;

import com.mergeerp.schoolservice.dto.request.CreateSectionRequest;
import com.mergeerp.schoolservice.dto.request.UpdateSectionRequest;
import com.mergeerp.schoolservice.dto.response.SectionResponse;
import com.mergeerp.schoolservice.entity.SchoolClass;
import com.mergeerp.schoolservice.entity.Section;
import com.mergeerp.schoolservice.enums.SectionStatus;
import com.mergeerp.schoolservice.exception.ClassNotFoundException;
import com.mergeerp.schoolservice.exception.DuplicateSectionNameException;
import com.mergeerp.schoolservice.exception.InvalidCapacityException;
import com.mergeerp.schoolservice.exception.SectionNotFoundException;
import com.mergeerp.schoolservice.repository.ClassRepository;
import com.mergeerp.schoolservice.repository.SectionRepository;
import com.mergeerp.schoolservice.service.SectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of Section Service
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SectionServiceImpl implements SectionService {
    
    private final SectionRepository sectionRepository;
    private final ClassRepository classRepository;
    
    @Override
    public SectionResponse createSection(UUID classId, CreateSectionRequest request, UUID createdBy) {
        log.info("Creating section for class: {}", classId);
        
        // 1. Validate class exists
        SchoolClass schoolClass = classRepository.findById(classId)
            .orElseThrow(() -> new ClassNotFoundException("Class not found with ID: " + classId));
        
        // 2. Check for duplicate section name (Business Rule: Unique per class)
        if (sectionRepository.existsByClassIdAndSectionName(classId, request.getSectionName())) {
            throw new DuplicateSectionNameException("Section '" + request.getSectionName() + "' already exists for this class");
        }
        
        // 3. Create section
        Section section = Section.builder()
            .classId(classId)
            .sectionName(request.getSectionName())
            .inChargeTeacherId(request.getInChargeTeacherId())
            .capacity(request.getCapacity())
            .currentStrength(0)
            .description(request.getDescription())
            .status(SectionStatus.ACTIVE)
            .createdBy(createdBy)
            .createdAt(Instant.now())
            .build();
        
        section = sectionRepository.save(section);
        
        log.info("Section created successfully: {}", section.getId());
        
        return mapToResponse(section, schoolClass.getClassName());
    }
    
    @Override
    public SectionResponse updateSection(UUID id, UpdateSectionRequest request, UUID updatedBy) {
        log.info("Updating section: {}", id);
        
        // 1. Find section
        Section section = sectionRepository.findById(id)
            .orElseThrow(() -> new SectionNotFoundException("Section not found with ID: " + id));
        
        // 2. Validate capacity (Business Rule: capacity >= currentStrength)
        if (request.getCapacity() != null && request.getCapacity() < section.getCurrentStrength()) {
            throw new InvalidCapacityException(
                "Capacity (" + request.getCapacity() + ") cannot be less than current strength (" + section.getCurrentStrength() + ")");
        }
        
        // 3. Update fields
        if (request.getSectionName() != null) {
            // Check for duplicate name
            if (!request.getSectionName().equals(section.getSectionName()) &&
                sectionRepository.existsByClassIdAndSectionName(section.getClassId(), request.getSectionName())) {
                throw new DuplicateSectionNameException("Section '" + request.getSectionName() + "' already exists for this class");
            }
            section.setSectionName(request.getSectionName());
        }
        if (request.getCapacity() != null) {
            section.setCapacity(request.getCapacity());
        }
        if (request.getInChargeTeacherId() != null) {
            section.setInChargeTeacherId(request.getInChargeTeacherId());
        }
        if (request.getDescription() != null) {
            section.setDescription(request.getDescription());
        }
        
        section.setUpdatedBy(updatedBy);
        section.setUpdatedAt(Instant.now());
        section = sectionRepository.save(section);
        
        log.info("Section updated successfully: {}", id);
        
        // Get class name
        SchoolClass schoolClass = classRepository.findById(section.getClassId())
            .orElse(null);
        String className = schoolClass != null ? schoolClass.getClassName() : null;
        
        return mapToResponse(section, className);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SectionResponse> getSections(UUID classId) {
        log.info("Fetching sections for class: {}", classId);
        
        List<Section> sections = sectionRepository.findByClassIdOrderBySectionName(classId);
        
        // Get class name
        SchoolClass schoolClass = classRepository.findById(classId)
            .orElse(null);
        String className = schoolClass != null ? schoolClass.getClassName() : null;
        
        return sections.stream()
            .map(s -> mapToResponse(s, className))
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public SectionResponse getSectionById(UUID id) {
        log.info("Fetching section: {}", id);
        
        Section section = sectionRepository.findById(id)
            .orElseThrow(() -> new SectionNotFoundException("Section not found with ID: " + id));
        
        // Get class name
        SchoolClass schoolClass = classRepository.findById(section.getClassId())
            .orElse(null);
        String className = schoolClass != null ? schoolClass.getClassName() : null;
        
        return mapToResponse(section, className);
    }
    
    @Override
    public void updateSectionStrength(UUID sectionId, Integer newStrength) {
        log.info("Updating section strength for section: {} to {}", sectionId, newStrength);
        
        // 1. Find section
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new SectionNotFoundException("Section not found with ID: " + sectionId));
        
        // 2. Validate capacity
        if (section.getCapacity() != null && newStrength > section.getCapacity()) {
            throw new InvalidCapacityException(
                "New strength (" + newStrength + ") exceeds section capacity (" + section.getCapacity() + ")");
        }
        
        // 3. Update strength
        section.setCurrentStrength(newStrength);
        section.setUpdatedAt(Instant.now());
        sectionRepository.save(section);
        
        log.info("Section strength updated successfully: {}", sectionId);
    }
    
    @Override
    public void deleteSection(UUID id) {
        log.info("Deleting section: {}", id);
        
        // 1. Find section
        Section section = sectionRepository.findById(id)
            .orElseThrow(() -> new SectionNotFoundException("Section not found with ID: " + id));
        
        // 2. Check for students (Business Rule: Cannot delete if students exist)
        if (section.getCurrentStrength() > 0) {
            throw new IllegalStateException("Cannot delete section with existing students. Remove students first.");
        }
        
        // 3. Soft delete (set status to ARCHIVED)
        section.setStatus(SectionStatus.ARCHIVED);
        section.setUpdatedAt(Instant.now());
        sectionRepository.save(section);
        
        log.info("Section deleted successfully: {}", id);
    }
    
    /**
     * Map entity to response DTO
     */
    private SectionResponse mapToResponse(Section section, String className) {
        Integer availableCapacity = null;
        if (section.getCapacity() != null) {
            availableCapacity = section.getCapacity() - section.getCurrentStrength();
        }
        
        return SectionResponse.builder()
            .id(section.getId())
            .classId(section.getClassId())
            .sectionName(section.getSectionName())
            .inChargeTeacherId(section.getInChargeTeacherId())
            .capacity(section.getCapacity())
            .currentStrength(section.getCurrentStrength())
            .status(section.getStatus())
            .description(section.getDescription())
            .createdBy(section.getCreatedBy())
            .updatedBy(section.getUpdatedBy())
            .createdAt(section.getCreatedAt())
            .updatedAt(section.getUpdatedAt())
            .className(className)
            .availableCapacity(availableCapacity)
            .build();
    }
}
