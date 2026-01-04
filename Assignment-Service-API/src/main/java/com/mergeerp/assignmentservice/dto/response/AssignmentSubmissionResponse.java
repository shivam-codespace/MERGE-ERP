package com.mergeerp.assignmentservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentSubmissionResponse {
    
    private UUID id;
    private UUID assignmentId;
    private UUID studentId;
    private String submissionText;
    private String fileUrl;
    private LocalDateTime submittedAt;
    private LocalDateTime gradedAt;
    private Double grade;
    private String remarks;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
