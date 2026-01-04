package com.mergeerp.transportservice.repository;

import com.mergeerp.transportservice.entity.StudentTransportAssignment;
import com.mergeerp.transportservice.enums.TransportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Student Transport Assignment Repository
 * Data access layer for StudentTransportAssignment entity
 */
@Repository
public interface StudentTransportAssignmentRepository extends JpaRepository<StudentTransportAssignment, UUID> {
    
    Optional<StudentTransportAssignment> findByStudentIdAndStatus(UUID studentId, TransportStatus status);
    
    Page<StudentTransportAssignment> findByRouteId(UUID routeId, Pageable pageable);
    
    Page<StudentTransportAssignment> findByRouteIdAndStatus(UUID routeId, TransportStatus status, Pageable pageable);
    
    List<StudentTransportAssignment> findByStudentId(UUID studentId);
    
    boolean existsByStudentIdAndRouteIdAndStatus(UUID studentId, UUID routeId, TransportStatus status);
    
    @Query("SELECT a FROM StudentTransportAssignment a " +
           "JOIN Route r ON a.routeId = r.id " +
           "WHERE r.schoolId = :schoolId AND a.status = :status")
    Page<StudentTransportAssignment> findBySchoolIdAndStatus(
        @Param("schoolId") UUID schoolId,
        @Param("status") TransportStatus status,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(a) FROM StudentTransportAssignment a WHERE a.routeId = :routeId AND a.status = :status")
    Long countByRouteIdAndStatus(@Param("routeId") UUID routeId, @Param("status") TransportStatus status);
}
