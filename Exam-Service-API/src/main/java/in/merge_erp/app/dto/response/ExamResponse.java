package in.merge_erp.app.dto.response;

import in.merge_erp.app.enums.ExamStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResponse {
    private UUID examId;
    private UUID schoolId;
    private String examName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String academicYear;
    private ExamStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
