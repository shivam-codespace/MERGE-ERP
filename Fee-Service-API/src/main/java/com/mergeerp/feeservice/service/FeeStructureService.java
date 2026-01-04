package com.mergeerp.feeservice.service;

import com.mergeerp.feeservice.dto.FeeStructureCreateRequest;
import com.mergeerp.feeservice.dto.FeeStructureResponse;
import com.mergeerp.feeservice.dto.FeeStructureUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FeeStructureService {
    
    FeeStructureResponse createFeeStructure(FeeStructureCreateRequest request, UUID createdBy, UUID schoolId);
    
    FeeStructureResponse updateFeeStructure(UUID id, FeeStructureUpdateRequest request, UUID userId, UUID schoolId);
    
    FeeStructureResponse getFeeStructureById(UUID id);
    
    Page<FeeStructureResponse> listFeeStructures(UUID schoolId, UUID classId, String academicYear, Pageable pageable);
    
    void deleteFeeStructure(UUID id, UUID userId, UUID schoolId);
}
