package in.merge_erp.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassResultSummaryResponse {
    private UUID examId;
    private String examName;
    private UUID classId;
    private UUID sectionId;
    private Integer totalStudents;
    private BigDecimal classAverage;
    private BigDecimal highestPercentage;
    private BigDecimal lowestPercentage;
    private List<TopperInfo> toppers;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopperInfo {
        private UUID studentId;
        private String studentName;
        private BigDecimal percentage;
        private String grade;
        private Integer rank;
    }
}
