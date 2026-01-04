package com.mergeerp.schoolservice.dto.response;

import com.mergeerp.schoolservice.enums.SchoolStatus;
import com.mergeerp.schoolservice.enums.SchoolType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "School response")
public class SchoolResponse {

    @Schema(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "School name", example = "Springfield International")
    private String schoolName;

    @Schema(description = "School type", example = "CBSE")
    private SchoolType schoolType;

    @Schema(description = "School code", example = "SCH202400001")
    private String schoolCode;

    @Schema(description = "Address", example = "Delhi NCR")
    private String address;

    @Schema(description = "City", example = "Noida")
    private String city;

    @Schema(description = "State", example = "UP")
    private String state;

    @Schema(description = "Country", example = "India")
    private String country;

    @Schema(description = "Pincode", example = "201301")
    private String pincode;

    @Schema(description = "Contact email", example = "contact@springfield.com")
    private String contactEmail;

    @Schema(description = "Contact phone", example = "9876543210")
    private String contactPhone;

    @Schema(description = "Logo URL", example = "https://example.com/logo.png")
    private String logoUrl;

    @Schema(description = "Status", example = "ACTIVE")
    private SchoolStatus status;

    @Schema(description = "Admin ID", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID adminId;

    @Schema(description = "Admin name", example = "John Doe")
    private String adminName;

    @Schema(description = "Created by", example = "550e8400-e29b-41d4-a716-446655440002")
    private UUID createdBy;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;
}
