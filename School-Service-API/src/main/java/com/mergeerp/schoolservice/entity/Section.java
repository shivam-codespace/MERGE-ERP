package com.mergeerp.schoolservice.entity;

import com.mergeerp.schoolservice.enums.SectionStatus;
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
 * Section Entity
 * Represents a section/division within a class
 * Business Rule: Unique section name per class
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "sections", indexes = {
    @Index(name = "idx_section_class_id", columnList = "class_id"),
    @Index(name = "idx_section_teacher_id", columnList = "in_charge_teacher_id"),
    @Index(name = "idx_section_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_class_section", columnNames = {"class_id", "section_name"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "class_id", nullable = false)
    private UUID classId;

    @Column(name = "section_name", nullable = false, length = 10)
    private String sectionName; // e.g., "A", "B", "C"

    @Column(name = "in_charge_teacher_id")
    private UUID inChargeTeacherId; // FK to Teacher (via Teacher-Service)

    @Column(name = "capacity")
    private Integer capacity; // Maximum students allowed

    @Column(name = "current_strength")
    @Builder.Default
    private Integer currentStrength = 0; // Current number of students

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SectionStatus status = SectionStatus.ACTIVE;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}
