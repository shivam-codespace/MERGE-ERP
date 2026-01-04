package com.mergeerp.teacherservice.entity;

import com.mergeerp.teacherservice.enums.TeacherStatus;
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
 * Teacher Status History Entity
 * Audit trail for teacher status changes
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "teacher_status_history",
    indexes = {
        @Index(name = "idx_teacher_id", columnList = "teacher_id"),
        @Index(name = "idx_changed_at", columnList = "changed_at")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class TeacherStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 20)
    private TeacherStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 20)
    private TeacherStatus toStatus;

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
