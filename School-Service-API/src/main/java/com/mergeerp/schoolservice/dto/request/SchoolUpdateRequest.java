package com.mergeerp.schoolservice.dto.request;

import com.mergeerp.schoolservice.enums.SchoolType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Update school request")
public class SchoolUpdateRequest {

    @Size(min = 3, max = 200, message = "School name must be between 3 and 200 characters")
    @Schema(description = "School name", example = "Springfield International")
    private String schoolName;

    @Schema(description = "School type", example = "CBSE")
    private SchoolType schoolType;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    @Schema(description = "School address", example = "Delhi NCR")
    private String address;

    @Size(max = 100, message = "City must not exceed 100 characters")
    @Schema(description = "City", example = "Noida")
    private String city;

    @Size(max = 100, message = "State must not exceed 100 characters")
    @Schema(description = "State", example = "UP")
    private String state;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Schema(description = "Country", example = "India")
    private String country;

    @Pattern(regexp = "^[0-9]{5,10}$", message = "Pincode must be 5-10 digits")
    @Schema(description = "Pincode", example = "201301")
    private String pincode;

    @Email(message = "Contact email must be valid")
    @Schema(description = "Contact email", example = "contact@springfield.com")
    private String contactEmail;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Contact phone must be valid")
    @Schema(description = "Contact phone", example = "9876543210")
    private String contactPhone;

    @Schema(description = "Logo URL", example = "https://example.com/logo.png")
    private String logoUrl;
}
