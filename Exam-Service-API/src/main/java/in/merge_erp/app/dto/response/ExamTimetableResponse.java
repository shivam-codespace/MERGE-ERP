package in.merge_erp.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamTimetableResponse {
    private UUID timetableId;
    private UUID examId;
    private UUID classId;
    private UUID sectionId;
    private UUID subjectId;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Instant createdAt;
    private Instant updatedAt;
}
