package com.mergeerp.transportservice.repository;

import com.mergeerp.transportservice.entity.Vehicle;
import com.mergeerp.transportservice.enums.TransportStatus;
import com.mergeerp.transportservice.enums.VehicleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Vehicle Repository
 * Data access layer for Vehicle entity
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
    
    Page<Vehicle> findBySchoolId(UUID schoolId, Pageable pageable);
    
    Page<Vehicle> findBySchoolIdAndStatus(UUID schoolId, TransportStatus status, Pageable pageable);
    
    Page<Vehicle> findByStatus(TransportStatus status, Pageable pageable);
    
    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);
    
    boolean existsByRegistrationNumber(String registrationNumber);
    
    @Query("SELECT v FROM Vehicle v WHERE " +
           "(:schoolId IS NULL OR v.schoolId = :schoolId) AND " +
           "(:status IS NULL OR v.status = :status) AND " +
           "(:vehicleType IS NULL OR v.vehicleType = :vehicleType)")
    Page<Vehicle> searchVehicles(
        @Param("schoolId") UUID schoolId,
        @Param("status") TransportStatus status,
        @Param("vehicleType") VehicleType vehicleType,
        Pageable pageable
    );
}
