package com.mergeerp.utilsservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeResponse {
    private UUID id;
    private UUID schoolId;
    private String title;
    private String content;
    private String noticeType;
    private String targetAudience;
    private UUID targetClassId;
    private String targetSection;
    private LocalDate publishDate;
    private LocalDate expiryDate;
    private String attachmentUrl;
    private UUID createdBy;
    private String createdByName;
    private String priority;
    private String status;
    private Boolean sendNotification;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String downloadUrl;
}
