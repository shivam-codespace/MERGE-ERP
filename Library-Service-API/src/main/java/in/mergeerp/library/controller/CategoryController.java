package in.mergeerp.library.controller;

import in.mergeerp.library.dto.CategoryRequest;
import in.mergeerp.library.dto.CategoryResponse;
import in.mergeerp.library.dto.StatusUpdateRequest;
import in.mergeerp.library.dto.SuccessResponse;
import in.mergeerp.library.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Tag(name = "Category Management", description = "APIs for managing book categories")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "Create a new category", description = "Add a new book category")
    public ResponseEntity<SuccessResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = categoryService.createCategory(request);
        SuccessResponse<CategoryResponse> successResponse = SuccessResponse.<CategoryResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CREATED.value())
                .message("Category created successfully")
                .data(response)
                .build();
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieve all active categories with pagination")
    public ResponseEntity<SuccessResponse<Page<CategoryResponse>>> getAllCategories(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<CategoryResponse> response = categoryService.getAllCategories(pageable);
        SuccessResponse<Page<CategoryResponse>> successResponse = SuccessResponse.<Page<CategoryResponse>>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Categories retrieved successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieve a specific category by its ID")
    public ResponseEntity<SuccessResponse<CategoryResponse>> getCategoryById(@PathVariable UUID id) {
        CategoryResponse response = categoryService.getCategoryById(id);
        SuccessResponse<CategoryResponse> successResponse = SuccessResponse.<CategoryResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Category retrieved successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update category", description = "Update an existing category")
    public ResponseEntity<SuccessResponse<CategoryResponse>> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = categoryService.updateCategory(id, request);
        SuccessResponse<CategoryResponse> successResponse = SuccessResponse.<CategoryResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Category updated successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update category status", description = "Activate or deactivate a category")
    public ResponseEntity<SuccessResponse<Void>> updateCategoryStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        categoryService.updateCategoryStatus(id, request);
        SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Category status updated successfully")
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category", description = "Soft delete a category (set status to INACTIVE)")
    public ResponseEntity<SuccessResponse<Void>> deleteCategory(@PathVariable UUID id) {
        categoryService.deleteCategory(id);
        SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Category deleted successfully")
                .build();
        return ResponseEntity.ok(successResponse);
    }
}
