package com.mergeerp.utilsservice.service;

import com.mergeerp.utilsservice.dto.request.NoticeRequest;
import com.mergeerp.utilsservice.dto.response.NoticeResponse;

import java.util.List;
import java.util.UUID;

public interface NoticeService {
    NoticeResponse createNotice(NoticeRequest request, UUID userId, String userName);
    NoticeResponse updateNotice(UUID noticeId, NoticeRequest request);
    NoticeResponse getNoticeById(UUID noticeId);
    List<NoticeResponse> getActiveNotices(UUID schoolId);
    List<NoticeResponse> getNoticesForAudience(UUID schoolId, String audience, UUID classId);
    void deleteNotice(UUID noticeId);
    byte[] downloadNotice(UUID noticeId);
}
