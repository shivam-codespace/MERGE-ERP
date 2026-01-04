package in.merge_erp.app.controller;

import in.merge_erp.app.dto.request.ExamCreateRequest;
import in.merge_erp.app.dto.request.ExamTimetableRequest;
import in.merge_erp.app.dto.response.ApiResponse;
import in.merge_erp.app.dto.response.ExamResponse;
import in.merge_erp.app.dto.response.ExamTimetableResponse;
import in.merge_erp.app.enums.ExamStatus;
import in.merge_erp.app.service.ExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/exams")
@Tag(name = "Exam Management", description = "APIs for managing exams and timetables")
@SecurityRequirement(name = "bearerAuth")
public class ExamController {
    
    private final ExamService examService;
    
    public ExamController(ExamService examService) {
        this.examService = examService;
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Create a new exam")
    public ResponseEntity<ApiResponse<ExamResponse>> createExam(
            @Valid @RequestBody ExamCreateRequest request,
            @RequestAttribute("userId") UUID createdBy,
            @RequestAttribute("schoolId") UUID schoolId) {
        
        ExamResponse exam = examService.createExam(request, createdBy, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Exam created successfully", exam));
    }
    
    @PutMapping("/{examId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Update an exam")
    public ResponseEntity<ApiResponse<ExamResponse>> updateExam(
            @PathVariable UUID examId,
            @Valid @RequestBody ExamCreateRequest request,
            @RequestAttribute("schoolId") UUID schoolId) {
        
        ExamResponse exam = examService.updateExam(examId, request, schoolId);
        return ResponseEntity.ok(ApiResponse.success("Exam updated successfully", exam));
    }
    
    @PatchMapping("/{examId}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Publish an exam")
    public ResponseEntity<ApiResponse<ExamResponse>> publishExam(
            @PathVariable UUID examId,
            @RequestAttribute("schoolId") UUID schoolId) {
        
        ExamResponse exam = examService.publishExam(examId, schoolId);
        return ResponseEntity.ok(ApiResponse.success("Exam published successfully", exam));
    }
    
    @GetMapping("/{examId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    @Operation(summary = "Get exam by ID")
    public ResponseEntity<ApiResponse<ExamResponse>> getExamById(
            @PathVariable UUID examId,
            @RequestAttribute("schoolId") UUID schoolId) {
        
        ExamResponse exam = examService.getExamById(examId, schoolId);
        return ResponseEntity.ok(ApiResponse.success("Exam retrieved successfully", exam));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    @Operation(summary = "List all exams")
    public ResponseEntity<ApiResponse<Page<ExamResponse>>> listExams(
            @RequestAttribute("schoolId") UUID schoolId,
            @RequestParam(required = false) ExamStatus status,
            @RequestParam(required = false) String academicYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<ExamResponse> exams = examService.listExams(schoolId, status, academicYear, pageable);
        return ResponseEntity.ok(ApiResponse.success("Exams retrieved successfully", exams));
    }
    
    @DeleteMapping("/{examId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Delete an exam (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deleteExam(
            @PathVariable UUID examId,
            @RequestAttribute("schoolId") UUID schoolId) {
        
        examService.deleteExam(examId, schoolId);
        return ResponseEntity.ok(ApiResponse.success("Exam deleted successfully", null));
    }
    
    @PostMapping("/{examId}/timetable")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    @Operation(summary = "Create exam timetable")
    public ResponseEntity<ApiResponse<List<ExamTimetableResponse>>> createTimetable(
            @PathVariable UUID examId,
            @Valid @RequestBody List<ExamTimetableRequest> requests,
            @RequestAttribute("schoolId") UUID schoolId) {
        
        List<ExamTimetableResponse> timetable = examService.createTimetable(examId, requests, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Timetable created successfully", timetable));
    }
    
    @GetMapping("/{examId}/timetable")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    @Operation(summary = "Get exam timetable")
    public ResponseEntity<ApiResponse<List<ExamTimetableResponse>>> getTimetable(
            @PathVariable UUID examId,
            @RequestParam UUID classId,
            @RequestParam UUID sectionId) {
        
        List<ExamTimetableResponse> timetable = examService.getTimetable(examId, classId, sectionId);
        return ResponseEntity.ok(ApiResponse.success("Timetable retrieved successfully", timetable));
    }
}
