package com.mergeerp.schoolservice.entity;

import com.mergeerp.schoolservice.enums.SchoolStatus;
import com.mergeerp.schoolservice.enums.SchoolType;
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

@Entity
@Table(name = "schools", indexes = {
    @Index(name = "idx_school_code", columnList = "school_code"),
    @Index(name = "idx_school_name", columnList = "school_name"),
    @Index(name = "idx_contact_email", columnList = "contact_email"),
    @Index(name = "idx_admin_id", columnList = "admin_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_city", columnList = "city")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "school_name", nullable = false, unique = true, length = 200)
    private String schoolName;

    @Enumerated(EnumType.STRING)
    @Column(name = "school_type", length = 50)
    private SchoolType schoolType;

    @Column(name = "school_code", nullable = false, unique = true, length = 50)
    private String schoolCode;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "pincode", length = 20)
    private String pincode;

    @Column(name = "contact_email", length = 150)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "board", length = 50)
    private String board; // e.g., "CBSE", "ICSE", "State Board", "IB"

    @Column(name = "medium", length = 50)
    private String medium; // e.g., "English", "Hindi", "Regional"

    @Column(name = "stream", length = 100)
    private String stream; // e.g., "Science", "Commerce", "Arts"

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "principal_name", length = 100)
    private String principalName;

    @Column(name = "established_year")
    private Integer establishedYear;

    @Column(name = "website", length = 255)
    private String website;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SchoolStatus status = SchoolStatus.ACTIVE;

    @Column(name = "admin_id")
    private UUID adminId;

    @Column(name = "created_by")
    private UUID createdBy;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}
