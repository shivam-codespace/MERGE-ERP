package com.mergeerp.schoolservice.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAcademicYearRequest {
    
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
}
