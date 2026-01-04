package com.mergeerp.assignmentservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentResponse {
    
    private UUID id;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private UUID createdByTeacherId;
    private UUID classId;
    private UUID subjectId;
    private UUID schoolId;
    private String attachmentUrl;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
