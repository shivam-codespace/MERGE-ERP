package com.mergeerp.feeservice.entity;

import com.mergeerp.feeservice.enums.FeeStructureStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "fee_structures", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"school_id", "class_id", "academic_year"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeStructure {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "class_id", nullable = false)
    private UUID classId;

    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @Column(name = "tuition_fee", nullable = false)
    private Double tuitionFee;

    @Column(name = "transport_fee", nullable = false)
    private Double transportFee;

    @Column(name = "exam_fee", nullable = false)
    private Double examFee;

    @Column(name = "lab_fee", nullable = false)
    private Double labFee;

    @Column(name = "sports_fee", nullable = false)
    private Double sportsFee;

    @Column(name = "other_fee", nullable = false)
    private Double otherFee;

    @Column(name = "total_fee", nullable = false)
    private Double totalFee;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FeeStructureStatus status = FeeStructureStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;
}
