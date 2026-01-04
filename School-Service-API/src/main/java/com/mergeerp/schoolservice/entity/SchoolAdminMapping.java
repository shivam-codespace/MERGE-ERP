package com.mergeerp.schoolservice.entity;

import com.mergeerp.schoolservice.enums.MappingStatus;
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
 * School Admin Mapping Entity
 * Maps a school administrator to a school
 * Business Rule: Only ONE active admin per school
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "school_admin_mappings", indexes = {
    @Index(name = "idx_admin_mapping_school_id", columnList = "school_id"),
    @Index(name = "idx_admin_mapping_admin_id", columnList = "admin_user_id"),
    @Index(name = "idx_admin_mapping_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class SchoolAdminMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "admin_user_id", nullable = false)
    private UUID adminUserId; // FK to User (via Auth-Service)

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private MappingStatus status = MappingStatus.ACTIVE;

    @Column(name = "assigned_by")
    private UUID assignedBy; // SuperAdmin who assigned this admin

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "assigned_at")
    private Instant assignedAt;

    @Column(name = "deactivated_at")
    private Instant deactivatedAt;

    @Column(name = "deactivated_by")
    private UUID deactivatedBy;

    @Column(name = "remarks", length = 500)
    private String remarks;
}
