package com.mergeerp.transportservice.entity;

import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.enums.VehicleType;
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
 * Vehicle Entity
 * Represents a transport vehicle in the system
 */
@Entity
@Table(name = "vehicles", indexes = {
    @Index(name = "idx_school_id", columnList = "school_id"),
    @Index(name = "idx_registration_number", columnList = "registration_number"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    
    @Column(name = "registration_number", nullable = false, unique = true, length = 20)
    private String registrationNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 10)
    private VehicleType vehicleType;
    
    @Column(nullable = false)
    private Integer capacity;
    
    @Column(name = "driver_name", nullable = false, length = 100)
    private String driverName;
    
    @Column(name = "driver_contact", nullable = false, length = 15)
    private String driverContact;
    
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
