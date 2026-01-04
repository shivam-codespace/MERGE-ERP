package com.mergeerp.schoolservice.entity;

import com.mergeerp.schoolservice.enums.ClassStatus;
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
 * Class Entity
 * Represents a class/grade in a school for a specific academic year
 * Business Rule: Unique class name per academic year per school
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "classes", indexes = {
    @Index(name = "idx_class_school_id", columnList = "school_id"),
    @Index(name = "idx_class_academic_year_id", columnList = "academic_year_id"),
    @Index(name = "idx_class_status", columnList = "status"),
    @Index(name = "idx_class_order", columnList = "order_index")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_school_year_class", columnNames = {"school_id", "academic_year_id", "class_name"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class SchoolClass {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "academic_year_id", nullable = false)
    private UUID academicYearId;

    @Column(name = "class_name", nullable = false, length = 50)
    private String className; // e.g., "1", "2", "LKG", "UKG", "10", "12"

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex; // For sorting: LKG=1, UKG=2, 1=3, 2=4, ..., 12=14

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ClassStatus status = ClassStatus.ACTIVE;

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
