package com.mergeerp.feeservice.repository;

import com.mergeerp.feeservice.entity.FeeStructure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FeeStructureRepository extends JpaRepository<FeeStructure, UUID> {

    Optional<FeeStructure> findByIdAndStatus(UUID id, FeeStructure.FeeStatus status);

    Optional<FeeStructure> findBySchoolIdAndClassIdAndAcademicYearAndStatus(
            UUID schoolId, UUID classId, String academicYear, FeeStructure.FeeStatus status);

    Page<FeeStructure> findBySchoolIdAndStatus(UUID schoolId, FeeStructure.FeeStatus status, Pageable pageable);

    Page<FeeStructure> findBySchoolIdAndClassIdAndStatus(
            UUID schoolId, UUID classId, FeeStructure.FeeStatus status, Pageable pageable);

    Page<FeeStructure> findBySchoolIdAndAcademicYearAndStatus(
            UUID schoolId, String academicYear, FeeStructure.FeeStatus status, Pageable pageable);

    Page<FeeStructure> findByStatus(FeeStructure.FeeStatus status, Pageable pageable);
}
