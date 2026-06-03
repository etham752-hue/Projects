package com.threads.service;

import com.threads.dto.ApiResponse;
import com.threads.dto.NotificationResponse;
import com.threads.model.Notification;
import com.threads.model.User;
import com.threads.repository.NotificationRepository;
import com.threads.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 通知服务
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void createNotification(String recipientId, String senderId,
                                   String type, String postId, String content) {
        if (recipientId.equals(senderId)) return;

        User recipient = userRepository.findById(recipientId).orElse(null);
        User sender = userRepository.findById(senderId).orElse(null);
        if (recipient == null || sender == null) return;

        Notification notification = new Notification();
        notification.setType(type);
        notification.setRecipient(recipient);
        notification.setSender(sender);
        notification.setPostId(postId);
        notification.setContent(content);
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    public ApiResponse<List<NotificationResponse>> getNotifications(String userId) {
        List<Notification> notifications =
                notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId);
        List<NotificationResponse> responses = notifications.stream()
                .map(this::toResponse).collect(Collectors.toList());
        return ApiResponse.success("success", responses);
    }

    public ApiResponse<Integer> getUnreadCount(String userId) {
        int count = notificationRepository.countByRecipientIdAndIsReadFalse(userId);
        return ApiResponse.success("success", count);
    }

    @Transactional
    public ApiResponse<?> markAsRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
        return ApiResponse.success("已标记为已读");
    }

    @Transactional
    public ApiResponse<?> markAllAsRead(String userId) {
        notificationRepository.markAllAsRead(userId);
        return ApiResponse.success("已全部标记为已读");
    }

    private NotificationResponse toResponse(Notification n) {
        NotificationResponse resp = new NotificationResponse();
        resp.setId(n.getId());
        resp.setType(n.getType());
        resp.setPostId(n.getPostId());
        resp.setContent(n.getContent());
        resp.setRead(n.isRead());
        resp.setCreatedAt(n.getCreatedAt());

        NotificationResponse.SenderDTO sd = new NotificationResponse.SenderDTO();
        sd.setId(n.getSender().getId());
        sd.setUsername(n.getSender().getUsername());
        sd.setAvatar(n.getSender().getAvatar());
        resp.setSender(sd);

        return resp;
    }
}
