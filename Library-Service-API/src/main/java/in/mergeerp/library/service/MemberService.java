package in.mergeerp.library.service;

import in.mergeerp.library.client.AuthServiceClient;
import in.mergeerp.library.dto.MemberCreateRequest;
import in.mergeerp.library.dto.MemberResponse;
import in.mergeerp.library.dto.MemberUpdateRequest;
import in.mergeerp.library.dto.StatusUpdateRequest;
import in.mergeerp.library.entity.LibraryMember;
import in.mergeerp.library.exception.BusinessException;
import in.mergeerp.library.exception.DuplicateResourceException;
import in.mergeerp.library.exception.ResourceNotFoundException;
import in.mergeerp.library.repository.LibraryMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberService {

    private final LibraryMemberRepository memberRepository;
    private final AuthServiceClient authServiceClient;

    @Transactional
    public MemberResponse createMember(MemberCreateRequest request) {
        log.info("Creating library member for user ID: {}", request.getUserId());

        // Validate user exists via auth service
        try {
            AuthServiceClient.UserResponse user = authServiceClient.getUserById(request.getUserId());
            log.info("User validated: {}", user.username());
        } catch (Exception e) {
            throw new BusinessException("Unable to validate user with ID: " + request.getUserId());
        }

        // Check for duplicate member
        if (memberRepository.findByUserId(request.getUserId()).isPresent()) {
            throw new DuplicateResourceException("Member already exists for user ID: " + request.getUserId());
        }

        LibraryMember member = LibraryMember.builder()
                .userId(request.getUserId())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .status(LibraryMember.MemberStatus.ACTIVE)
                .build();

        LibraryMember savedMember = memberRepository.save(member);
        log.info("Library member created successfully with ID: {}", savedMember.getId());

        return mapToResponse(savedMember);
    }

    @Transactional
    public MemberResponse updateMember(UUID id, MemberUpdateRequest request) {
        log.info("Updating library member with ID: {}", id);

        LibraryMember member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + id));

        if (request.getFullName() != null) {
            member.setFullName(request.getFullName());
        }
        if (request.getEmail() != null) {
            member.setEmail(request.getEmail());
        }
        if (request.getMobile() != null) {
            member.setMobile(request.getMobile());
        }

        LibraryMember updatedMember = memberRepository.save(member);
        log.info("Library member updated successfully with ID: {}", updatedMember.getId());

        return mapToResponse(updatedMember);
    }

    @Transactional
    public void updateMemberStatus(UUID id, StatusUpdateRequest request) {
        log.info("Updating member status with ID: {}", id);

        LibraryMember member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + id));

        try {
            LibraryMember.MemberStatus status = LibraryMember.MemberStatus.valueOf(request.getStatus().toUpperCase());
            member.setStatus(status);
            memberRepository.save(member);
            log.info("Member status updated successfully to: {}", status);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Invalid status value. Must be ACTIVE, INACTIVE, or BLOCKED");
        }
    }

    public MemberResponse getMemberById(UUID id) {
        log.info("Fetching member with ID: {}", id);

        LibraryMember member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + id));

        return mapToResponse(member);
    }

    public Page<MemberResponse> searchMembers(String fullName, String email, String status, Pageable pageable) {
        log.info("Searching members with filters - fullName: {}, email: {}, status: {}", fullName, email, status);

        LibraryMember.MemberStatus memberStatus = null;
        if (status != null) {
            try {
                memberStatus = LibraryMember.MemberStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid status value. Must be ACTIVE, INACTIVE, or BLOCKED");
            }
        }

        Page<LibraryMember> members = memberRepository.searchMembers(fullName, email, memberStatus, pageable);
        return members.map(this::mapToResponse);
    }

    private MemberResponse mapToResponse(LibraryMember member) {
        return MemberResponse.builder()
                .id(member.getId())
                .userId(member.getUserId())
                .fullName(member.getFullName())
                .email(member.getEmail())
                .mobile(member.getMobile())
                .status(member.getStatus().name())
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .build();
    }
}
