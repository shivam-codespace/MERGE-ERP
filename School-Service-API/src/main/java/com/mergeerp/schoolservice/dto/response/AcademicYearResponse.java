package com.mergeerp.schoolservice.dto.response;

import com.mergeerp.schoolservice.enums.AcademicYearStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicYearResponse {
    
    private UUID id;
    private UUID schoolId;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private AcademicYearStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
