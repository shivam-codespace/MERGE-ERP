package com.mergeerp.utilsservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class NoticeRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Content is required")
    private String content;
    
    @NotBlank(message = "Notice type is required")
    private String noticeType; // HOLIDAY, EXAM, EVENT, GENERAL, URGENT
    
    @NotBlank(message = "Target audience is required")
    private String targetAudience; // ALL, STUDENTS, TEACHERS, PARENTS, SPECIFIC_CLASS
    
    private UUID targetClassId;
    
    private String targetSection;
    
    @NotNull(message = "Publish date is required")
    private LocalDate publishDate;
    
    private LocalDate expiryDate;
    
    private String attachmentUrl;
    
    private String priority = "NORMAL"; // LOW, NORMAL, HIGH, URGENT
    
    private Boolean sendNotification = false;
}
