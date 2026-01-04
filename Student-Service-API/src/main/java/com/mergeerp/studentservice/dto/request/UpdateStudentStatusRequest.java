package com.mergeerp.studentservice.dto.request;

import com.mergeerp.studentservice.enums.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Update Student Status Request DTO
 * For status lifecycle management
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Update student status request")
public class UpdateStudentStatusRequest {

    @NotNull(message = "Status is required")
    @Schema(description = "New status", example = "INACTIVE", required = true)
    private StudentStatus status;

    @NotNull(message = "Reason is required")
    @Size(min = 10, max = 500, message = "Reason must be between 10 and 500 characters")
    @Schema(description = "Reason for status change", example = "Student on medical leave", required = true)
    private String reason;

    @Size(max = 1000, message = "Remarks must not exceed 1000 characters")
    @Schema(description = "Additional remarks", example = "Expected to return in 2 weeks")
    private String remarks;
}
