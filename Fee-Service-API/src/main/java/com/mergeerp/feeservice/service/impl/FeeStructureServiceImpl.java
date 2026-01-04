package com.mergeerp.feeservice.service.impl;

import com.mergeerp.feeservice.dto.FeeStructureCreateRequest;
import com.mergeerp.feeservice.dto.FeeStructureResponse;
import com.mergeerp.feeservice.dto.FeeStructureUpdateRequest;
import com.mergeerp.feeservice.entity.FeeStructure;
import com.mergeerp.feeservice.enums.FeeStructureStatus;
import com.mergeerp.feeservice.exception.DuplicateFeeStructureException;
import com.mergeerp.feeservice.exception.FeeStructureNotFoundException;
import com.mergeerp.feeservice.exception.UnauthorizedAccessException;
import com.mergeerp.feeservice.mapper.FeeStructureMapper;
import com.mergeerp.feeservice.repository.FeeStructureRepository;
import com.mergeerp.feeservice.service.FeeStructureService;
import com.mergeerp.feeservice.util.FeeCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FeeStructureServiceImpl implements FeeStructureService {
    
    private final FeeStructureRepository feeStructureRepository;
    private final FeeStructureMapper feeStructureMapper;
    private final FeeCalculator feeCalculator;
    
    @Override
    public FeeStructureResponse createFeeStructure(FeeStructureCreateRequest request, UUID createdBy, UUID schoolId) {
        log.info("Creating fee structure for school: {}, class: {}, year: {}", 
                schoolId, request.getClassId(), request.getAcademicYear());
        
        // Check for duplicate
        feeStructureRepository.findBySchoolIdAndClassIdAndAcademicYearAndStatus(
                schoolId, request.getClassId(), request.getAcademicYear(), FeeStructureStatus.ACTIVE)
                .ifPresent(existing -> {
                    throw new DuplicateFeeStructureException(
                            "Fee structure already exists for this school, class, and academic year");
                });
        
        // Map to entity
        FeeStructure feeStructure = feeStructureMapper.toEntity(request);
        feeStructure.setSchoolId(schoolId);
        feeStructure.setCreatedBy(createdBy);
        feeStructure.setStatus(FeeStructureStatus.ACTIVE);
        
        // Calculate total fee
        Double totalFee = feeCalculator.calculateTotalFee(
                request.getTuitionFee(),
                request.getTransportFee(),
                request.getExamFee(),
                request.getLabFee(),
                request.getSportsFee(),
                request.getOtherFee()
        );
        feeStructure.setTotalFee(totalFee);
        
        // Save
        FeeStructure saved = feeStructureRepository.save(feeStructure);
        log.info("Fee structure created successfully with ID: {}", saved.getId());
        
        return feeStructureMapper.toResponse(saved);
    }
    
    @Override
    public FeeStructureResponse updateFeeStructure(UUID id, FeeStructureUpdateRequest request, 
                                                   UUID userId, UUID schoolId) {
        log.info("Updating fee structure: {} by user: {}", id, userId);
        
        FeeStructure feeStructure = feeStructureRepository.findByIdAndStatus(id, FeeStructureStatus.ACTIVE)
                .orElseThrow(() -> new FeeStructureNotFoundException("Fee structure not found with ID: " + id));
        
        // Check authorization
        if (!feeStructure.getSchoolId().equals(schoolId)) {
            throw new UnauthorizedAccessException("You are not authorized to update this fee structure");
        }
        
        // Update fields
        feeStructureMapper.updateEntityFromRequest(request, feeStructure);
        
        // Recalculate total fee
        Double totalFee = feeCalculator.calculateTotalFee(
                feeStructure.getTuitionFee(),
                feeStructure.getTransportFee(),
                feeStructure.getExamFee(),
                feeStructure.getLabFee(),
                feeStructure.getSportsFee(),
                feeStructure.getOtherFee()
        );
        feeStructure.setTotalFee(totalFee);
        
        FeeStructure updated = feeStructureRepository.save(feeStructure);
        log.info("Fee structure updated successfully: {}", id);
        
        return feeStructureMapper.toResponse(updated);
    }
    
    @Override
    @Transactional(readOnly = true)
    public FeeStructureResponse getFeeStructureById(UUID id) {
        log.info("Fetching fee structure: {}", id);
        
        FeeStructure feeStructure = feeStructureRepository.findByIdAndStatus(id, FeeStructureStatus.ACTIVE)
                .orElseThrow(() -> new FeeStructureNotFoundException("Fee structure not found with ID: " + id));
        
        return feeStructureMapper.toResponse(feeStructure);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<FeeStructureResponse> listFeeStructures(UUID schoolId, UUID classId, 
                                                        String academicYear, Pageable pageable) {
        log.info("Listing fee structures with filters");
        
        Page<FeeStructure> feeStructures;
        
        if (classId != null && academicYear != null) {
            feeStructures = feeStructureRepository.findBySchoolIdAndClassIdAndStatus(
                    schoolId, classId, FeeStructureStatus.ACTIVE, pageable);
        } else if (academicYear != null) {
            feeStructures = feeStructureRepository.findBySchoolIdAndAcademicYearAndStatus(
                    schoolId, academicYear, FeeStructureStatus.ACTIVE, pageable);
        } else {
            feeStructures = feeStructureRepository.findBySchoolIdAndStatus(
                    schoolId, FeeStructureStatus.ACTIVE, pageable);
        }
        
        return feeStructures.map(feeStructureMapper::toResponse);
    }
    
    @Override
    public void deleteFeeStructure(UUID id, UUID userId, UUID schoolId) {
        log.info("Deleting fee structure: {} by user: {}", id, userId);
        
        FeeStructure feeStructure = feeStructureRepository.findByIdAndStatus(id, FeeStructureStatus.ACTIVE)
                .orElseThrow(() -> new FeeStructureNotFoundException("Fee structure not found with ID: " + id));
        
        // Check authorization
        if (!feeStructure.getSchoolId().equals(schoolId)) {
            throw new UnauthorizedAccessException("You are not authorized to delete this fee structure");
        }
        
        // Soft delete
        feeStructure.setStatus(FeeStructureStatus.DELETED);
        feeStructureRepository.save(feeStructure);
        
        log.info("Fee structure deleted successfully: {}", id);
    }
}
