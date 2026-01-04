package in.mergeerp.library.controller;

import in.mergeerp.library.dto.*;
import in.mergeerp.library.service.MemberService;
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
@RequestMapping("/members")
@RequiredArgsConstructor
@Tag(name = "Member Management", description = "APIs for managing library members")
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @Operation(summary = "Create a new member", description = "Register a new library member (validates user via auth-service)")
    public ResponseEntity<SuccessResponse<MemberResponse>> createMember(@Valid @RequestBody MemberCreateRequest request) {
        MemberResponse response = memberService.createMember(request);
        SuccessResponse<MemberResponse> successResponse = SuccessResponse.<MemberResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CREATED.value())
                .message("Member created successfully")
                .data(response)
                .build();
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Search members", description = "Search members with filters and pagination")
    public ResponseEntity<SuccessResponse<Page<MemberResponse>>> searchMembers(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<MemberResponse> response = memberService.searchMembers(fullName, email, status, pageable);
        SuccessResponse<Page<MemberResponse>> successResponse = SuccessResponse.<Page<MemberResponse>>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Members retrieved successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get member by ID", description = "Retrieve a specific member by their ID")
    public ResponseEntity<SuccessResponse<MemberResponse>> getMemberById(@PathVariable UUID id) {
        MemberResponse response = memberService.getMemberById(id);
        SuccessResponse<MemberResponse> successResponse = SuccessResponse.<MemberResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Member retrieved successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update member", description = "Update an existing member's information")
    public ResponseEntity<SuccessResponse<MemberResponse>> updateMember(
            @PathVariable UUID id,
            @Valid @RequestBody MemberUpdateRequest request) {
        MemberResponse response = memberService.updateMember(id, request);
        SuccessResponse<MemberResponse> successResponse = SuccessResponse.<MemberResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Member updated successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update member status", description = "Activate, deactivate, or block a member")
    public ResponseEntity<SuccessResponse<Void>> updateMemberStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        memberService.updateMemberStatus(id, request);
        SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Member status updated successfully")
                .build();
        return ResponseEntity.ok(successResponse);
    }
}
