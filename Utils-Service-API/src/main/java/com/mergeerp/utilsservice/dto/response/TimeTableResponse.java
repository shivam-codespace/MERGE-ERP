package com.mergeerp.utilsservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeTableResponse {
    private UUID id;
    private UUID schoolId;
    private UUID classId;
    private String section;
    private String academicYear;
    private String semester;
    private List<TimeTableEntry> entries;
    private String downloadUrl;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeTableEntry {
        private UUID id;
        private String dayOfWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private UUID subjectId;
        private String subjectName;
        private UUID teacherId;
        private String teacherName;
        private String roomNumber;
        private String status;
    }
}
