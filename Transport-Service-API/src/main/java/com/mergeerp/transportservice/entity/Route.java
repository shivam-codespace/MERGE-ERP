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
 * Route Entity
 * Represents a transport route with pick-up and drop points
 */
@Entity
@Table(name = "routes", indexes = {
    @Index(name = "idx_school_id", columnList = "school_id"),
    @Index(name = "idx_vehicle_id", columnList = "vehicle_id"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    
    @Column(name = "route_name", nullable = false, length = 100)
    private String routeName;
    
    @Column(name = "vehicle_id", nullable = false)
    private UUID vehicleId;
    
    @Column(name = "start_location", nullable = false)
    private String startLocation;
    
    @Column(name = "end_location", nullable = false)
    private String endLocation;
    
    @Column(name = "pick_up_points", columnDefinition = "TEXT")
    private String pickUpPoints; // JSON array stored as string
    
    @Column(name = "drop_points", columnDefinition = "TEXT")
    private String dropPoints; // JSON array stored as string
    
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
