package com.mergeerp.parentservice.dto;

import com.mergeerp.parentservice.enums.ParentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for parent information with mapped students
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentWithStudentsResponse {
    
    private UUID id;
    private UUID schoolId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gender;
    private String address;
    private ParentStatus status;
    private UUID userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<StudentInfo> students;
}
