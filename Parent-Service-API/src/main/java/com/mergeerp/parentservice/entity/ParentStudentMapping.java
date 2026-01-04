package com.mergeerp.parentservice.entity;

import com.mergeerp.parentservice.enums.MappingType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Parent-Student mapping entity representing the relationship between parents and students
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "parent_student_mappings", indexes = {
    @Index(name = "idx_mapping_parent_id", columnList = "parent_id"),
    @Index(name = "idx_mapping_student_id", columnList = "student_id"),
    @Index(name = "idx_mapping_type", columnList = "mapping_type"),
    @Index(name = "idx_mapping_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(ParentStudentMapping.ParentStudentMappingId.class)
public class ParentStudentMapping {
    
    /**
     * Parent ID (part of composite key)
     */
    @Id
    @Column(name = "parent_id", nullable = false)
    private UUID parentId;
    
    /**
     * Student ID (part of composite key)
     */
    @Id
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    
    /**
     * Type of relationship (FATHER, MOTHER, GUARDIAN)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "mapping_type", nullable = false, length = 20)
    private MappingType mappingType;
    
    /**
     * Additional description of the relationship
     */
    @Column(name = "relationship_description", length = 255)
    private String relationshipDescription;
    
    /**
     * Whether this mapping is active
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    /**
     * Timestamp when mapping was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when mapping was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * User ID who created this mapping
     */
    @Column(name = "created_by")
    private UUID createdBy;
    
    /**
     * User ID who last updated this mapping
     */
    @Column(name = "updated_by")
    private UUID updatedBy;
    
    /**
     * Composite key class for Parent-Student mapping
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParentStudentMappingId implements Serializable {
        private UUID parentId;
        private UUID studentId;
    }
}
