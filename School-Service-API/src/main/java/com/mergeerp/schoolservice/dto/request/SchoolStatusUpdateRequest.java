package com.mergeerp.schoolservice.dto.request;

import com.mergeerp.schoolservice.enums.SchoolStatus;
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
@Schema(description = "Update school status request")
public class SchoolStatusUpdateRequest {

    @NotNull(message = "Status is required")
    @Schema(description = "School status", example = "ACTIVE", required = true)
    private SchoolStatus status;
}
