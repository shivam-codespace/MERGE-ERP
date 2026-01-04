package com.mergeerp.documentservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentAuditLogResponse {
    private UUID id;
    private UUID documentId;
    private UUID userId;
    private String action;
    private LocalDateTime actionAt;
}
