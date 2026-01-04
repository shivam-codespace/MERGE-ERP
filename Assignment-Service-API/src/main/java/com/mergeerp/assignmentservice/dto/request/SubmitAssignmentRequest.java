package com.mergeerp.assignmentservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitAssignmentRequest {
    
    @NotBlank(message = "Submission text is required")
    private String submissionText;
    
    private MultipartFile file;
}
