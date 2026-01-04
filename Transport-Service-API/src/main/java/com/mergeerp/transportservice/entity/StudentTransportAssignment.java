package com.mergeerp.transportservice.entity;

import com.mergeerp.transportservice.enums.TransportStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Student Transport Assignment Entity
 * Represents a student's assignment to a specific route
 */
@Entity
@Table(name = "student_transport_assignments", 
       uniqueConstraints = @UniqueConstraint(
           name = "uk_student_route",
           columnNames = {"student_id", "route_id"}
       ),
       indexes = {
    @Index(name = "idx_student_id", columnList = "student_id"),
    @Index(name = "idx_route_id", columnList = "route_id"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTransportAssignment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    
    @Column(name = "route_id", nullable = false)
    private UUID routeId;
    
    @Column(name = "pick_up_point", nullable = false)
    private String pickUpPoint;
    
    @Column(name = "drop_point", nullable = false)
    private String dropPoint;
    
    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private TransportStatus status = TransportStatus.ACTIVE;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
