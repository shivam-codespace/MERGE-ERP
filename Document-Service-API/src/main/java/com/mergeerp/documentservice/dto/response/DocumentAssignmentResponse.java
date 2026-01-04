package com.mergeerp.documentservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentAssignmentResponse {
    private UUID id;
    private UUID documentId;
    private String targetRole;
    private UUID targetClassId;
    private List<UUID> targetStudentIds;
    private LocalDateTime assignedAt;
    private String status;
}
