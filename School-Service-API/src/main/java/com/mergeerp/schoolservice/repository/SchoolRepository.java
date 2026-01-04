package com.mergeerp.schoolservice.repository;

import com.mergeerp.schoolservice.entity.School;
import com.mergeerp.schoolservice.enums.SchoolStatus;
import com.mergeerp.schoolservice.enums.SchoolType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SchoolRepository extends JpaRepository<School, UUID> {

    boolean existsBySchoolNameIgnoreCase(String schoolName);

    boolean existsBySchoolCode(String schoolCode);

    Optional<School> findBySchoolCode(String schoolCode);

    Optional<School> findByAdminId(UUID adminId);

    Page<School> findAllByStatus(SchoolStatus status, Pageable pageable);

    Page<School> findAllBySchoolType(SchoolType schoolType, Pageable pageable);

    Page<School> findAllByCity(String city, Pageable pageable);

    @Query("SELECT s FROM School s WHERE " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:schoolType IS NULL OR s.schoolType = :schoolType) AND " +
           "(:city IS NULL OR LOWER(s.city) = LOWER(:city))")
    Page<School> findSchoolsWithFilters(
            @Param("status") SchoolStatus status,
            @Param("schoolType") SchoolType schoolType,
            @Param("city") String city,
            Pageable pageable
    );

    @Query("SELECT s FROM School s WHERE " +
           "LOWER(s.schoolName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.schoolCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.contactEmail) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.city) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<School> searchSchools(@Param("search") String search, Pageable pageable);

    long countByStatus(SchoolStatus status);

    long countBySchoolType(SchoolType schoolType);
}
