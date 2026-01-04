package com.mergeerp.utilsservice.repository;

import com.mergeerp.utilsservice.entity.TimeTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TimeTableRepository extends JpaRepository<TimeTable, UUID> {
    
    List<TimeTable> findBySchoolIdAndClassIdAndSectionAndAcademicYear(
        UUID schoolId, UUID classId, String section, String academicYear
    );
    
    List<TimeTable> findBySchoolIdAndTeacherIdAndAcademicYear(
        UUID schoolId, UUID teacherId, String academicYear
    );
    
    @Query("SELECT t FROM TimeTable t WHERE t.schoolId = :schoolId " +
           "AND t.teacherId = :teacherId AND t.dayOfWeek = :dayOfWeek " +
           "AND t.academicYear = :academicYear " +
           "AND ((t.startTime <= :endTime AND t.endTime >= :startTime))")
    List<TimeTable> findTeacherClashes(
        UUID schoolId, UUID teacherId, String dayOfWeek, 
        LocalTime startTime, LocalTime endTime, String academicYear
    );
    
    @Query("SELECT t FROM TimeTable t WHERE t.schoolId = :schoolId " +
           "AND t.roomNumber = :roomNumber AND t.dayOfWeek = :dayOfWeek " +
           "AND t.academicYear = :academicYear " +
           "AND ((t.startTime <= :endTime AND t.endTime >= :startTime))")
    List<TimeTable> findRoomClashes(
        UUID schoolId, String roomNumber, String dayOfWeek,
        LocalTime startTime, LocalTime endTime, String academicYear
    );
}
