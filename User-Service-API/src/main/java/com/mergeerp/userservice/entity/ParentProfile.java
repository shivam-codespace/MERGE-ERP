package com.mergeerp.userservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "parent_profiles", indexes = {
    @Index(name = "idx_parent_user_id", columnList = "user_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ParentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "parent_children", joinColumns = @JoinColumn(name = "parent_id"))
    @Column(name = "child_id")
    @Builder.Default
    private List<UUID> childIds = new ArrayList<>();

    @Column(length = 100)
    private String occupation;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation_to_student", length = 20)
    private RelationType relationToStudent;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "created_at")
    private Instant createdAt;
}
