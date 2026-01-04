package in.merge_erp.app.service;

import in.merge_erp.app.dto.request.MarksCreateRequest;
import in.merge_erp.app.dto.request.MarksUpdateRequest;
import in.merge_erp.app.dto.response.MarksResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface MarksService {
    MarksResponse addMarks(MarksCreateRequest request, UUID teacherId);
    MarksResponse updateMarks(UUID markId, MarksUpdateRequest request, UUID teacherId);
    MarksResponse getMarksById(UUID markId);
    Page<MarksResponse> getMarksByTeacher(UUID teacherId, Pageable pageable);
    void deleteMarks(UUID markId, UUID teacherId);
}
