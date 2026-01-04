package in.merge_erp.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarksResponse {
    private UUID markId;
    private UUID studentId;
    private UUID examId;
    private UUID subjectId;
    private UUID classId;
    private UUID sectionId;
    private UUID teacherId;
    private BigDecimal marksObtained;
    private BigDecimal maximumMarks;
    private BigDecimal percentage;
    private String grade;
    private String remarks;
    private Instant createdAt;
    private Instant updatedAt;
}
