package in.merge_erp.app.controller;

import in.merge_erp.app.dto.request.MarksCreateRequest;
import in.merge_erp.app.dto.request.MarksUpdateRequest;
import in.merge_erp.app.dto.response.ApiResponse;
import in.merge_erp.app.dto.response.MarksResponse;
import in.merge_erp.app.service.MarksService;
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

import java.util.UUID;

@RestController
@RequestMapping("/marks")
@Tag(name = "Marks Management", description = "APIs for managing student marks")
@SecurityRequirement(name = "bearerAuth")
public class MarksController {
    
    private final MarksService marksService;
    
    public MarksController(MarksService marksService) {
        this.marksService = marksService;
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Add marks for a student")
    public ResponseEntity<ApiResponse<MarksResponse>> addMarks(
            @Valid @RequestBody MarksCreateRequest request,
            @RequestAttribute("userId") UUID teacherId) {
        
        MarksResponse marks = marksService.addMarks(request, teacherId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Marks added successfully", marks));
    }
    
    @PutMapping("/{markId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Update marks")
    public ResponseEntity<ApiResponse<MarksResponse>> updateMarks(
            @PathVariable UUID markId,
            @Valid @RequestBody MarksUpdateRequest request,
            @RequestAttribute("userId") UUID teacherId) {
        
        MarksResponse marks = marksService.updateMarks(markId, request, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Marks updated successfully", marks));
    }
    
    @GetMapping("/{markId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get marks by ID")
    public ResponseEntity<ApiResponse<MarksResponse>> getMarksById(@PathVariable UUID markId) {
        MarksResponse marks = marksService.getMarksById(markId);
        return ResponseEntity.ok(ApiResponse.success("Marks retrieved successfully", marks));
    }
    
    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get marks by teacher")
    public ResponseEntity<ApiResponse<Page<MarksResponse>>> getMarksByTeacher(
            @PathVariable UUID teacherId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<MarksResponse> marks = marksService.getMarksByTeacher(teacherId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Marks retrieved successfully", marks));
    }
    
    @DeleteMapping("/{markId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Delete marks")
    public ResponseEntity<ApiResponse<Void>> deleteMarks(
            @PathVariable UUID markId,
            @RequestAttribute("userId") UUID teacherId) {
        
        marksService.deleteMarks(markId, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Marks deleted successfully", null));
    }
}
