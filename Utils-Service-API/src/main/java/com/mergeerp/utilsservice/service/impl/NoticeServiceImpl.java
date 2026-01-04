package com.mergeerp.utilsservice.service.impl;

import com.mergeerp.utilsservice.client.NotificationServiceClient;
import com.mergeerp.utilsservice.dto.request.NoticeRequest;
import com.mergeerp.utilsservice.dto.response.NoticeResponse;
import com.mergeerp.utilsservice.entity.Notice;
import com.mergeerp.utilsservice.exception.ResourceNotFoundException;
import com.mergeerp.utilsservice.repository.NoticeRepository;
import com.mergeerp.utilsservice.service.NoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoticeServiceImpl implements NoticeService {
    
    private final NoticeRepository noticeRepository;
    private final NotificationServiceClient notificationServiceClient;
    
    @Override
    @Transactional
    public NoticeResponse createNotice(NoticeRequest request, UUID userId, String userName) {
        log.info("Creating notice: {}", request.getTitle());
        
        Notice notice = Notice.builder()
            .schoolId(request.getSchoolId())
            .title(request.getTitle())
            .content(request.getContent())
            .noticeType(request.getNoticeType())
            .targetAudience(request.getTargetAudience())
            .targetClassId(request.getTargetClassId())
            .targetSection(request.getTargetSection())
            .publishDate(request.getPublishDate())
            .expiryDate(request.getExpiryDate())
            .attachmentUrl(request.getAttachmentUrl())
            .createdBy(userId)
            .createdByName(userName)
            .priority(request.getPriority())
            .status(request.getPublishDate().equals(LocalDate.now()) ? "PUBLISHED" : "DRAFT")
            .sendNotification(request.getSendNotification())
            .build();
        
        notice = noticeRepository.save(notice);
        log.info("Notice created successfully: {}", notice.getId());
        
        // Send notification if requested
        if (request.getSendNotification() && "PUBLISHED".equals(notice.getStatus())) {
            sendNoticeNotification(notice);
        }
        
        return mapToResponse(notice);
    }
    
    @Override
    @Transactional
    public NoticeResponse updateNotice(UUID noticeId, NoticeRequest request) {
        log.info("Updating notice: {}", noticeId);
        
        Notice notice = noticeRepository.findById(noticeId)
            .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));
        
        notice.setTitle(request.getTitle());
        notice.setContent(request.getContent());
        notice.setNoticeType(request.getNoticeType());
        notice.setTargetAudience(request.getTargetAudience());
        notice.setTargetClassId(request.getTargetClassId());
        notice.setTargetSection(request.getTargetSection());
        notice.setPublishDate(request.getPublishDate());
        notice.setExpiryDate(request.getExpiryDate());
        notice.setAttachmentUrl(request.getAttachmentUrl());
        notice.setPriority(request.getPriority());
        
        notice = noticeRepository.save(notice);
        log.info("Notice updated successfully: {}", noticeId);
        
        return mapToResponse(notice);
    }
    
    @Override
    public NoticeResponse getNoticeById(UUID noticeId) {
        log.info("Fetching notice: {}", noticeId);
        
        Notice notice = noticeRepository.findById(noticeId)
            .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));
        
        return mapToResponse(notice);
    }
    
    @Override
    public List<NoticeResponse> getActiveNotices(UUID schoolId) {
        log.info("Fetching active notices for school: {}", schoolId);
        
        List<Notice> notices = noticeRepository.findActiveNotices(schoolId, LocalDate.now());
        
        return notices.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<NoticeResponse> getNoticesForAudience(UUID schoolId, String audience, UUID classId) {
        log.info("Fetching notices for audience: {} in school: {}", audience, schoolId);
        
        List<Notice> notices = noticeRepository.findNoticesForAudience(
            schoolId, audience, classId, LocalDate.now()
        );
        
        return notices.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void deleteNotice(UUID noticeId) {
        log.info("Deleting notice: {}", noticeId);
        
        Notice notice = noticeRepository.findById(noticeId)
            .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));
        
        notice.setStatus("ARCHIVED");
        noticeRepository.save(notice);
        
        log.info("Notice archived successfully: {}", noticeId);
    }
    
    @Override
    public byte[] downloadNotice(UUID noticeId) {
        log.info("Downloading notice: {}", noticeId);
        
        Notice notice = noticeRepository.findById(noticeId)
            .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));
        
        // Generate PDF of notice
        // Implementation would go here
        throw new UnsupportedOperationException("Notice PDF download not yet implemented");
    }
    
    private void sendNoticeNotification(Notice notice) {
        try {
            Map<String, Object> notificationRequest = new HashMap<>();
            notificationRequest.put("schoolId", notice.getSchoolId());
            notificationRequest.put("title", notice.getTitle());
            notificationRequest.put("message", notice.getContent());
            notificationRequest.put("type", "NOTICE");
            notificationRequest.put("targetAudience", notice.getTargetAudience());
            notificationRequest.put("priority", notice.getPriority());
            
            notificationServiceClient.sendNotification(notificationRequest);
            log.info("Notification sent for notice: {}", notice.getId());
        } catch (Exception e) {
            log.error("Failed to send notification for notice: {}", notice.getId(), e);
        }
    }
    
    private NoticeResponse mapToResponse(Notice notice) {
        return NoticeResponse.builder()
            .id(notice.getId())
            .schoolId(notice.getSchoolId())
            .title(notice.getTitle())
            .content(notice.getContent())
            .noticeType(notice.getNoticeType())
            .targetAudience(notice.getTargetAudience())
            .targetClassId(notice.getTargetClassId())
            .targetSection(notice.getTargetSection())
            .publishDate(notice.getPublishDate())
            .expiryDate(notice.getExpiryDate())
            .attachmentUrl(notice.getAttachmentUrl())
            .createdBy(notice.getCreatedBy())
            .createdByName(notice.getCreatedByName())
            .priority(notice.getPriority())
            .status(notice.getStatus())
            .sendNotification(notice.getSendNotification())
            .createdAt(notice.getCreatedAt())
            .updatedAt(notice.getUpdatedAt())
            .downloadUrl("/api/v1/utils/notices/" + notice.getId() + "/download")
            .build();
    }
}
