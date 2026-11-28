package com.klef.soa.sdp.service;

import com.klef.soa.sdp.dto.NotificationRequest;
import com.klef.soa.sdp.dto.NotificationResponse;

import java.util.List;

public interface NotificationService {

    NotificationResponse addNotification(NotificationRequest notificationRequest);

    List<NotificationResponse> getAllNotifications();

    NotificationResponse getNotificationById(Long id);

    NotificationResponse updateNotification(Long id, NotificationRequest notificationRequest);

    void deleteNotification(Long id);

    List<NotificationResponse> getNotificationsByUserId(Long userId);

    NotificationResponse markAsRead(Long id);
}
