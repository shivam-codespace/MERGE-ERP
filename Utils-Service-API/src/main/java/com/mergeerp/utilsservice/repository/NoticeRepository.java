package com.mergeerp.utilsservice.repository;

import com.mergeerp.utilsservice.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface NoticeRepository extends JpaRepository<Notice, UUID> {
    
    List<Notice> findBySchoolIdAndStatus(UUID schoolId, String status);
    
    List<Notice> findBySchoolIdAndTargetAudience(UUID schoolId, String targetAudience);
    
    @Query("SELECT n FROM Notice n WHERE n.schoolId = :schoolId " +
           "AND n.status = 'PUBLISHED' " +
           "AND n.publishDate <= :currentDate " +
           "AND (n.expiryDate IS NULL OR n.expiryDate >= :currentDate) " +
           "ORDER BY n.priority DESC, n.publishDate DESC")
    List<Notice> findActiveNotices(UUID schoolId, LocalDate currentDate);
    
    @Query("SELECT n FROM Notice n WHERE n.schoolId = :schoolId " +
           "AND n.status = 'PUBLISHED' " +
           "AND (n.targetAudience = 'ALL' OR n.targetAudience = :audience " +
           "OR (n.targetAudience = 'SPECIFIC_CLASS' AND n.targetClassId = :classId)) " +
           "AND n.publishDate <= :currentDate " +
           "AND (n.expiryDate IS NULL OR n.expiryDate >= :currentDate) " +
           "ORDER BY n.priority DESC, n.publishDate DESC")
    List<Notice> findNoticesForAudience(
        UUID schoolId, String audience, UUID classId, LocalDate currentDate
    );
}
