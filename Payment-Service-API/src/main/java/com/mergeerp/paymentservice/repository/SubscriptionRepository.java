package com.mergeerp.paymentservice.repository;

import com.mergeerp.paymentservice.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Subscription Repository
 * Handles database operations for school subscriptions
 */
@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    
    List<Subscription> findBySchoolId(UUID schoolId);
    
    Optional<Subscription> findBySchoolIdAndStatus(UUID schoolId, String status);
    
    List<Subscription> findByStatus(String status);
    
    Optional<Subscription> findTopBySchoolIdOrderByCreatedAtDesc(UUID schoolId);
}
