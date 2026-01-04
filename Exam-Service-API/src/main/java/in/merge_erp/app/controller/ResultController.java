package in.merge_erp.app.controller;

import in.merge_erp.app.dto.response.ApiResponse;
import in.merge_erp.app.dto.response.ClassResultSummaryResponse;
import in.merge_erp.app.dto.response.StudentResultResponse;
import in.merge_erp.app.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/results")
@Tag(name = "Results & Reports", description = "APIs for viewing exam results and reports")
@SecurityRequirement(name = "bearerAuth")
public class ResultController {
    
    private final ResultService resultService;
    
    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }
    
    @GetMapping("/student/{studentId}/exam/{examId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    @Operation(summary = "Get student result for an exam")
    public ResponseEntity<ApiResponse<StudentResultResponse>> getStudentResult(
            @PathVariable UUID studentId,
            @PathVariable UUID examId,
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") UUID userId) {
        
        StudentResultResponse result = resultService.getStudentResult(studentId, examId, role, userId);
        return ResponseEntity.ok(ApiResponse.success("Result retrieved successfully", result));
    }
    
    @GetMapping("/class/{classId}/section/{sectionId}/exam/{examId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get class result summary for an exam")
    public ResponseEntity<ApiResponse<ClassResultSummaryResponse>> getClassResult(
            @PathVariable UUID classId,
            @PathVariable UUID sectionId,
            @PathVariable UUID examId,
            @RequestAttribute("role") String role,
            @RequestAttribute("schoolId") UUID userSchoolId) {
        
        ClassResultSummaryResponse result = resultService.getClassResult(classId, sectionId, examId, role, userSchoolId);
        return ResponseEntity.ok(ApiResponse.success("Class result retrieved successfully", result));
    }
}
