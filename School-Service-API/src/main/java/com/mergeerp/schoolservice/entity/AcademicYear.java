package com.mergeerp.schoolservice.entity;

import com.mergeerp.schoolservice.enums.AcademicYearStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Academic Year Entity
 * Represents an academic year for a school
 * Business Rule: Only ONE active academic year per school
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "academic_years", indexes = {
    @Index(name = "idx_academic_year_school_id", columnList = "school_id"),
    @Index(name = "idx_academic_year_status", columnList = "status"),
    @Index(name = "idx_academic_year_dates", columnList = "start_date, end_date")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_school_year_name", columnNames = {"school_id", "name"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class AcademicYear {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "name", nullable = false, length = 50)
    private String name; // e.g., "2024-2025"

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private AcademicYearStatus status = AcademicYearStatus.INACTIVE;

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
