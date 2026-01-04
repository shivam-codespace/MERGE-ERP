package com.mergeerp.utilsservice.controller;

import com.mergeerp.utilsservice.dto.ApiResponse;
import com.mergeerp.utilsservice.dto.request.TimeTableRequest;
import com.mergeerp.utilsservice.dto.response.TimeTableResponse;
import com.mergeerp.utilsservice.service.TimeTableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/utils/timetable")
@RequiredArgsConstructor
@Tag(name = "Timetable", description = "Timetable generation and management APIs")
public class TimeTableController {
    
    private final TimeTableService timeTableService;
    
    @PostMapping("/generate")
    @Operation(summary = "Generate timetable", description = "Generate timetable for a class with clash detection")
    public ResponseEntity<ApiResponse<TimeTableResponse>> generateTimeTable(
            @Valid @RequestBody TimeTableRequest request,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-User-Role") String role) {
        
        TimeTableResponse response = timeTableService.generateTimeTable(request, userId, role);
        return ResponseEntity.ok(ApiResponse.success("Timetable generated successfully", response));
    }
    
    @GetMapping("/class/{classId}")
    @Operation(summary = "Get timetable by class", description = "Retrieve timetable for a specific class")
    public ResponseEntity<ApiResponse<TimeTableResponse>> getTimeTableByClass(
            @PathVariable UUID classId,
            @RequestParam UUID schoolId,
            @RequestParam(required = false) String section,
            @RequestParam String academicYear) {
        
        TimeTableResponse response = timeTableService.getTimeTableByClass(schoolId, classId, section, academicYear);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/teacher/{teacherId}")
    @Operation(summary = "Get timetable by teacher", description = "Retrieve timetable for a specific teacher")
    public ResponseEntity<ApiResponse<TimeTableResponse>> getTimeTableByTeacher(
            @PathVariable UUID teacherId,
            @RequestParam UUID schoolId,
            @RequestParam String academicYear) {
        
        TimeTableResponse response = timeTableService.getTimeTableByTeacher(schoolId, teacherId, academicYear);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/{classId}/download")
    @Operation(summary = "Download timetable", description = "Download timetable in PDF or Excel format")
    public ResponseEntity<byte[]> downloadTimeTable(
            @PathVariable UUID classId,
            @RequestParam(defaultValue = "PDF") String format) {
        
        byte[] document = timeTableService.downloadTimeTable(classId, format);
        
        String contentType = format.equalsIgnoreCase("EXCEL") ? 
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" : 
            "application/pdf";
        
        String fileName = "timetable_" + classId + "." + format.toLowerCase();
        
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
            .body(document);
    }
}
