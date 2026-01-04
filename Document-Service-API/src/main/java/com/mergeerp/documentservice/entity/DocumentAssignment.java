package com.mergeerp.documentservice.entity;

import com.mergeerp.documentservice.enums.DocumentStatus;
import com.mergeerp.documentservice.enums.TargetRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "document_assignments", indexes = {
    @Index(name = "idx_document_id", columnList = "document_id"),
    @Index(name = "idx_target_class_id", columnList = "target_class_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentAssignment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "document_id", nullable = false)
    private UUID documentId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "target_role", nullable = false, length = 20)
    private TargetRole targetRole;
    
    @Column(name = "target_class_id")
    private UUID targetClassId;
    
    @Column(name = "target_student_ids", columnDefinition = "TEXT")
    private String targetStudentIds;
    
    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.ACTIVE;
}
