package com.mergeerp.studentservice.entity;

import com.mergeerp.studentservice.enums.RelationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

/**
 * Student Guardian Mapping Entity
 * Many-to-Many relationship between students and guardians/parents
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "student_guardian_mappings",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_guardian", columnNames = {"student_id", "guardian_id"})
    },
    indexes = {
        @Index(name = "idx_student_id", columnList = "student_id"),
        @Index(name = "idx_guardian_id", columnList = "guardian_id"),
        @Index(name = "idx_is_primary", columnList = "is_primary")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class StudentGuardianMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Column(name = "guardian_id", nullable = false)
    private UUID guardianId;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation_type", nullable = false, length = 20)
    private RelationType relationType;

    @Column(name = "is_primary")
    @Builder.Default
    private Boolean isPrimary = false;

    @Column(name = "is_emergency_contact")
    @Builder.Default
    private Boolean isEmergencyContact = false;

    @Column(name = "can_pickup")
    @Builder.Default
    private Boolean canPickup = false;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "created_by")
    private UUID createdBy;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}
