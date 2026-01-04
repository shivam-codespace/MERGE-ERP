package in.mergeerp.library.controller;

import in.mergeerp.library.dto.IssueRequest;
import in.mergeerp.library.dto.IssueResponse;
import in.mergeerp.library.dto.SuccessResponse;
import in.mergeerp.library.service.IssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/issues")
@RequiredArgsConstructor
@Tag(name = "Issue & Return Management", description = "APIs for managing book issues and returns")
public class IssueController {

    private final IssueService issueService;

    @PostMapping
    @Operation(summary = "Issue a book", description = "Issue a book to a member (validates availability and member status)")
    public ResponseEntity<SuccessResponse<IssueResponse>> issueBook(@Valid @RequestBody IssueRequest request) {
        IssueResponse response = issueService.issueBook(request);
        SuccessResponse<IssueResponse> successResponse = SuccessResponse.<IssueResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CREATED.value())
                .message("Book issued successfully")
                .data(response)
                .build();
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/return")
    @Operation(summary = "Return a book", description = "Return an issued book (calculates fine if overdue)")
    public ResponseEntity<SuccessResponse<IssueResponse>> returnBook(@PathVariable UUID id) {
        IssueResponse response = issueService.returnBook(id);
        SuccessResponse<IssueResponse> successResponse = SuccessResponse.<IssueResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Book returned successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @GetMapping
    @Operation(summary = "Search issue records", description = "Search issue records with filters and pagination")
    public ResponseEntity<SuccessResponse<Page<IssueResponse>>> searchIssueRecords(
            @RequestParam(required = false) UUID memberId,
            @RequestParam(required = false) UUID bookId,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<IssueResponse> response = issueService.searchIssueRecords(memberId, bookId, status, pageable);
        SuccessResponse<Page<IssueResponse>> successResponse = SuccessResponse.<Page<IssueResponse>>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Issue records retrieved successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get issue record by ID", description = "Retrieve a specific issue record by its ID")
    public ResponseEntity<SuccessResponse<IssueResponse>> getIssueById(@PathVariable UUID id) {
        IssueResponse response = issueService.getIssueById(id);
        SuccessResponse<IssueResponse> successResponse = SuccessResponse.<IssueResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Issue record retrieved successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }
}
