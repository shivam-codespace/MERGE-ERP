package in.merge_erp.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResultResponse {
    private UUID studentId;
    private UUID examId;
    private String examName;
    private String overallPercentage;
    private String grade;
    private Integer rank;
    private Integer totalStudents;
    private List<SubjectResult> subjects;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubjectResult {
        private UUID subjectId;
        private String subjectName;
        private String marksObtained;
        private String maximumMarks;
        private String percentage;
        private String grade;
        private String remarks;
    }
}
