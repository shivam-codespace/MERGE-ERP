package com.mergeerp.studentservice.repository;

import com.mergeerp.studentservice.entity.StudentAddress;
import com.mergeerp.studentservice.enums.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StudentAddress entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface StudentAddressRepository extends JpaRepository<StudentAddress, UUID> {

    /**
     * Find all addresses for a student
     */
    List<StudentAddress> findByStudentId(UUID studentId);

    /**
     * Find address by student and type
     */
    Optional<StudentAddress> findByStudentIdAndAddressType(UUID studentId, AddressType addressType);

    /**
     * Check if address exists for student and type
     */
    boolean existsByStudentIdAndAddressType(UUID studentId, AddressType addressType);

    /**
     * Delete all addresses for a student
     */
    void deleteByStudentId(UUID studentId);
}
