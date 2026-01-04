package com.mergeerp.studentservice.dto.request;

import com.mergeerp.studentservice.enums.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Patch Student Request DTO
 * For minimal partial updates (status, class, section, etc.)
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Patch student request for minimal updates")
public class PatchStudentRequest {

    @Schema(description = "Student status", example = "ACTIVE")
    private StudentStatus status;

    @Schema(description = "Class ID", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID classId;

    @Schema(description = "Section ID", example = "550e8400-e29b-41d4-a716-446655440002")
    private UUID sectionId;

    @Size(max = 20, message = "Roll number must not exceed 20 characters")
    @Schema(description = "Roll number", example = "001")
    private String rollNumber;

    @Size(max = 1000, message = "Remarks must not exceed 1000 characters")
    @Schema(description = "Remarks", example = "Updated information")
    private String remarks;

    @Size(max = 500, message = "Reason must not exceed 500 characters")
    @Schema(description = "Reason for update", example = "Class promotion")
    private String reason;
}
