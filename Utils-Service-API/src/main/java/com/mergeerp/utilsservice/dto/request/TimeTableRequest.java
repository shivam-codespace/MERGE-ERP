package com.mergeerp.utilsservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
public class TimeTableRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotNull(message = "Class ID is required")
    private UUID classId;
    
    private String section;
    
    @NotBlank(message = "Academic year is required")
    private String academicYear;
    
    private String semester;
    
    @NotNull(message = "Timetable entries are required")
    private List<TimeTableEntry> entries;
    
    @Data
    public static class TimeTableEntry {
        @NotBlank(message = "Day of week is required")
        private String dayOfWeek;
        
        @NotNull(message = "Start time is required")
        private LocalTime startTime;
        
        @NotNull(message = "End time is required")
        private LocalTime endTime;
        
        @NotNull(message = "Subject ID is required")
        private UUID subjectId;
        
        private String subjectName;
        
        @NotNull(message = "Teacher ID is required")
        private UUID teacherId;
        
        private String teacherName;
        
        private String roomNumber;
    }
}
