package com.mergeerp.notificationservice.controller;

import com.mergeerp.notificationservice.dto.NotificationTemplateRequest;
import com.mergeerp.notificationservice.dto.NotificationTemplateResponse;
import com.mergeerp.notificationservice.dto.SuccessResponse;
import com.mergeerp.notificationservice.enums.NotificationType;
import com.mergeerp.notificationservice.service.NotificationTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Notification template controller
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/notifications/templates")
@RequiredArgsConstructor
@Tag(name = "Notification Templates", description = "Template management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationTemplateController {
    
    private final NotificationTemplateService templateService;
    
    @PostMapping
    @Operation(summary = "Create template", description = "Create a new notification template (Admin only)")
    public ResponseEntity<SuccessResponse<NotificationTemplateResponse>> createTemplate(
            @Valid @RequestBody NotificationTemplateRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        
        NotificationTemplateResponse response = templateService.createTemplate(request, userId);
        
        SuccessResponse<NotificationTemplateResponse> successResponse = SuccessResponse.<NotificationTemplateResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Template created successfully")
                .data(response)
                .build();
        
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }
    
    @GetMapping
    @Operation(summary = "List templates", description = "List notification templates with filters")
    public ResponseEntity<SuccessResponse<Page<NotificationTemplateResponse>>> listTemplates(
            @Parameter(description = "School ID filter") @RequestParam(required = false) UUID schoolId,
            @Parameter(description = "Type filter") @RequestParam(required = false) NotificationType type,
            @Parameter(description = "Active status filter") @RequestParam(required = false) Boolean isActive,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<NotificationTemplateResponse> response = templateService.listTemplates(schoolId, type, isActive, pageable);
        
        SuccessResponse<Page<NotificationTemplateResponse>> successResponse = SuccessResponse.<Page<NotificationTemplateResponse>>builder()
                .status(HttpStatus.OK.value())
                .message("Templates retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get template by ID", description = "Retrieve template details")
    public ResponseEntity<SuccessResponse<NotificationTemplateResponse>> getTemplate(
            @Parameter(description = "Template ID") @PathVariable UUID id) {
        
        NotificationTemplateResponse response = templateService.getTemplateById(id);
        
        SuccessResponse<NotificationTemplateResponse> successResponse = SuccessResponse.<NotificationTemplateResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Template retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @GetMapping("/code/{templateCode}")
    @Operation(summary = "Get template by code", description = "Retrieve template by code with best-match logic")
    public ResponseEntity<SuccessResponse<NotificationTemplateResponse>> getTemplateByCode(
            @Parameter(description = "Template code") @PathVariable String templateCode,
            @Parameter(description = "School ID for best-match") @RequestParam(required = false) UUID schoolId) {
        
        NotificationTemplateResponse response = templateService.getTemplateByCode(templateCode, schoolId);
        
        SuccessResponse<NotificationTemplateResponse> successResponse = SuccessResponse.<NotificationTemplateResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Template retrieved successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update template", description = "Update an existing template (Admin only)")
    public ResponseEntity<SuccessResponse<NotificationTemplateResponse>> updateTemplate(
            @Parameter(description = "Template ID") @PathVariable UUID id,
            @Valid @RequestBody NotificationTemplateRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        
        NotificationTemplateResponse response = templateService.updateTemplate(id, request, userId);
        
        SuccessResponse<NotificationTemplateResponse> successResponse = SuccessResponse.<NotificationTemplateResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Template updated successfully")
                .data(response)
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete template", description = "Soft delete a template (Admin only)")
    public ResponseEntity<SuccessResponse<String>> deleteTemplate(
            @Parameter(description = "Template ID") @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        
        UUID userId = (UUID) httpRequest.getAttribute("userId");
        
        templateService.deleteTemplate(id, userId);
        
        SuccessResponse<String> successResponse = SuccessResponse.<String>builder()
                .status(HttpStatus.OK.value())
                .message("Template deleted successfully")
                .data("Template has been soft deleted")
                .build();
        
        return ResponseEntity.ok(successResponse);
    }
}
