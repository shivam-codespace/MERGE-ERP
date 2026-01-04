package com.mergeerp.teacherservice.entity;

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
 * Teacher Subject Mapping Entity
 * Represents subject assignments for teachers
 * A teacher can teach multiple subjects
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "teacher_subject_mappings",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_teacher_subject", columnNames = {"teacher_id", "subject_id"})
    },
    indexes = {
        @Index(name = "idx_teacher_id", columnList = "teacher_id"),
        @Index(name = "idx_subject_id", columnList = "subject_id"),
        @Index(name = "idx_school_id", columnList = "school_id")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class TeacherSubjectMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "subject_id", nullable = false)
    private UUID subjectId;

    @Column(name = "subject_name", length = 100)
    private String subjectName;

    @Column(name = "is_primary")
    @Builder.Default
    private Boolean isPrimary = false;

    @Column(name = "assigned_by")
    private UUID assignedBy;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}
