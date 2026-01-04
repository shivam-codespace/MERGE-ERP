package com.mergeerp.studentservice.entity;

import com.mergeerp.studentservice.enums.StudentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

/**
 * Student Status History Entity
 * Audit trail for student status changes
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "student_status_history",
    indexes = {
        @Index(name = "idx_student_id", columnList = "student_id"),
        @Index(name = "idx_changed_at", columnList = "changed_at")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class StudentStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 20)
    private StudentStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 20)
    private StudentStatus toStatus;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "remarks", length = 1000)
    private String remarks;

    @Column(name = "changed_by", nullable = false)
    private UUID changedBy;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "changed_at")
    private Instant changedAt;
}
