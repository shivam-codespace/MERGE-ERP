package com.mergeerp.schoolservice.dto.request;

import com.mergeerp.schoolservice.enums.SchoolType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Create school request")
public class SchoolCreateRequest {

    @NotBlank(message = "School name is required")
    @Size(min = 3, max = 200, message = "School name must be between 3 and 200 characters")
    @Schema(description = "School name", example = "Springfield International", required = true)
    private String schoolName;

    @NotNull(message = "School type is required")
    @Schema(description = "School type", example = "CBSE", required = true)
    private SchoolType schoolType;

    @NotBlank(message = "Address is required")
    @Size(max = 500, message = "Address must not exceed 500 characters")
    @Schema(description = "School address", example = "Delhi NCR", required = true)
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    @Schema(description = "City", example = "Noida", required = true)
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must not exceed 100 characters")
    @Schema(description = "State", example = "UP", required = true)
    private String state;

    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Schema(description = "Country", example = "India", required = true)
    private String country;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[0-9]{5,10}$", message = "Pincode must be 5-10 digits")
    @Schema(description = "Pincode", example = "201301", required = true)
    private String pincode;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Contact email must be valid")
    @Schema(description = "Contact email", example = "contact@springfield.com", required = true)
    private String contactEmail;

    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Contact phone must be valid")
    @Schema(description = "Contact phone", example = "9876543210", required = true)
    private String contactPhone;

    @Schema(description = "Logo URL", example = "https://example.com/logo.png")
    private String logoUrl;
}
