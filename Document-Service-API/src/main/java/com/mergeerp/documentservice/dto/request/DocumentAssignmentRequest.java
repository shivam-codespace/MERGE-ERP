package com.mergeerp.documentservice.dto.request;

import com.mergeerp.documentservice.enums.TargetRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentAssignmentRequest {
    
    @NotNull(message = "Document ID is required")
    private UUID documentId;
    
    @NotNull(message = "Target role is required")
    private TargetRole targetRole;
    
    private UUID targetClassId;
    
    private List<UUID> targetStudentIds;
}
