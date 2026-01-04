package com.mergeerp.feeservice.controller;

import com.mergeerp.feeservice.dto.ApiResponse;
import com.mergeerp.feeservice.dto.FeeStructureCreateRequest;
import com.mergeerp.feeservice.dto.FeeStructureResponse;
import com.mergeerp.feeservice.dto.FeeStructureUpdateRequest;
import com.mergeerp.feeservice.service.FeeStructureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/fees/structure")
@RequiredArgsConstructor
@Tag(name = "Fee Structure Management", description = "APIs for managing fee structures")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*")
public class FeeStructureController {
    
    private final FeeStructureService feeStructureService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "Create fee structure", description = "Create a new fee structure for a class")
    public ResponseEntity<ApiResponse<FeeStructureResponse>> createFeeStructure(
            @Valid @RequestBody FeeStructureCreateRequest request,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal.get("userId").toString());
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        FeeStructureResponse response = feeStructureService.createFeeStructure(request, userId, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Fee structure created successfully", response));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "Update fee structure", description = "Update an existing fee structure")
    public ResponseEntity<ApiResponse<FeeStructureResponse>> updateFeeStructure(
            @PathVariable UUID id,
            @Valid @RequestBody FeeStructureUpdateRequest request,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal.get("userId").toString());
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        FeeStructureResponse response = feeStructureService.updateFeeStructure(id, request, userId, schoolId);
        return ResponseEntity.ok(ApiResponse.success("Fee structure updated successfully", response));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get fee structure", description = "Get fee structure by ID")
    public ResponseEntity<ApiResponse<FeeStructureResponse>> getFeeStructure(@PathVariable UUID id) {
        FeeStructureResponse response = feeStructureService.getFeeStructureById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping
    @Operation(summary = "List fee structures", description = "List fee structures with filters")
    public ResponseEntity<ApiResponse<Page<FeeStructureResponse>>> listFeeStructures(
            @RequestParam(required = false) UUID classId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<FeeStructureResponse> response = feeStructureService.listFeeStructures(
                schoolId, classId, academicYear, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_SUPER_ADMIN', 'ROLE_SCHOOL_ADMIN')")
    @Operation(summary = "Delete fee structure", description = "Soft delete a fee structure")
    public ResponseEntity<ApiResponse<Void>> deleteFeeStructure(
            @PathVariable UUID id,
            Authentication authentication) {
        
        Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal.get("userId").toString());
        UUID schoolId = UUID.fromString(principal.get("schoolId").toString());
        
        feeStructureService.deleteFeeStructure(id, userId, schoolId);
        return ResponseEntity.ok(ApiResponse.success("Fee structure deleted successfully", null));
    }
}
