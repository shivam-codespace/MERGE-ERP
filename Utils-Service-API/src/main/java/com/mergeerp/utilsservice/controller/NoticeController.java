package com.mergeerp.utilsservice.controller;

import com.mergeerp.utilsservice.dto.ApiResponse;
import com.mergeerp.utilsservice.dto.request.NoticeRequest;
import com.mergeerp.utilsservice.dto.response.NoticeResponse;
import com.mergeerp.utilsservice.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/utils/notice")
@RequiredArgsConstructor
@Tag(name = "Notice", description = "Notice creation and management APIs")
public class NoticeController {
    
    private final NoticeService noticeService;
    
    @PostMapping("/create")
    @Operation(summary = "Create notice", description = "Create a new notice for school")
    public ResponseEntity<ApiResponse<NoticeResponse>> createNotice(
            @Valid @RequestBody NoticeRequest request,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-User-Name") String userName) {
        
        NoticeResponse response = noticeService.createNotice(request, userId, userName);
        return ResponseEntity.ok(ApiResponse.success("Notice created successfully", response));
    }
    
    @PutMapping("/{noticeId}")
    @Operation(summary = "Update notice", description = "Update an existing notice")
    public ResponseEntity<ApiResponse<NoticeResponse>> updateNotice(
            @PathVariable UUID noticeId,
            @Valid @RequestBody NoticeRequest request) {
        
        NoticeResponse response = noticeService.updateNotice(noticeId, request);
        return ResponseEntity.ok(ApiResponse.success("Notice updated successfully", response));
    }
    
    @GetMapping("/{noticeId}")
    @Operation(summary = "Get notice by ID", description = "Retrieve a specific notice")
    public ResponseEntity<ApiResponse<NoticeResponse>> getNoticeById(@PathVariable UUID noticeId) {
        NoticeResponse response = noticeService.getNoticeById(noticeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/active")
    @Operation(summary = "Get active notices", description = "Retrieve all active notices for a school")
    public ResponseEntity<ApiResponse<List<NoticeResponse>>> getActiveNotices(
            @RequestParam UUID schoolId) {
        
        List<NoticeResponse> responses = noticeService.getActiveNotices(schoolId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
    
    @GetMapping("/audience")
    @Operation(summary = "Get notices for audience", description = "Retrieve notices for specific audience")
    public ResponseEntity<ApiResponse<List<NoticeResponse>>> getNoticesForAudience(
            @RequestParam UUID schoolId,
            @RequestParam String audience,
            @RequestParam(required = false) UUID classId) {
        
        List<NoticeResponse> responses = noticeService.getNoticesForAudience(schoolId, audience, classId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
    
    @DeleteMapping("/{noticeId}")
    @Operation(summary = "Delete notice", description = "Archive a notice")
    public ResponseEntity<ApiResponse<Void>> deleteNotice(@PathVariable UUID noticeId) {
        noticeService.deleteNotice(noticeId);
        return ResponseEntity.ok(ApiResponse.success("Notice deleted successfully", null));
    }
    
    @GetMapping("/{noticeId}/download")
    @Operation(summary = "Download notice", description = "Download notice as PDF")
    public ResponseEntity<byte[]> downloadNotice(@PathVariable UUID noticeId) {
        byte[] document = noticeService.downloadNotice(noticeId);
        
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"notice.pdf\"")
            .body(document);
    }
}
