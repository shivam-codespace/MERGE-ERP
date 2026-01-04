package com.mergeerp.transportservice.repository;

import com.mergeerp.transportservice.entity.Route;
import com.mergeerp.transportservice.enums.TransportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Route Repository
 * Data access layer for Route entity
 */
@Repository
public interface RouteRepository extends JpaRepository<Route, UUID> {
    
    Page<Route> findBySchoolId(UUID schoolId, Pageable pageable);
    
    Page<Route> findBySchoolIdAndStatus(UUID schoolId, TransportStatus status, Pageable pageable);
    
    Page<Route> findByVehicleId(UUID vehicleId, Pageable pageable);
    
    Page<Route> findByStatus(TransportStatus status, Pageable pageable);
    
    List<Route> findByVehicleIdAndStatus(UUID vehicleId, TransportStatus status);
    
    @Query("SELECT r FROM Route r WHERE " +
           "(:schoolId IS NULL OR r.schoolId = :schoolId) AND " +
           "(:vehicleId IS NULL OR r.vehicleId = :vehicleId) AND " +
           "(:status IS NULL OR r.status = :status)")
    Page<Route> searchRoutes(
        @Param("schoolId") UUID schoolId,
        @Param("vehicleId") UUID vehicleId,
        @Param("status") TransportStatus status,
        Pageable pageable
    );
}
