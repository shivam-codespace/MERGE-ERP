package com.mergeerp.teacherservice.dto.request;

import com.mergeerp.teacherservice.enums.TeacherStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Update teacher status request")
public class TeacherStatusUpdateRequest {

    @NotNull(message = "Status is required")
    @Schema(description = "Teacher status", example = "ACTIVE", required = true)
    private TeacherStatus status;
}
