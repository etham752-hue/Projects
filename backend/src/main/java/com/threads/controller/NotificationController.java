package com.threads.controller;

import com.threads.dto.ApiResponse;
import com.threads.dto.NotificationResponse;
import com.threads.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知控制器
 * 处理通知查询和已读标记
 *
 * 接口路径：/api/notifications
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    private String getCurrentUserId(Authentication auth) {
        return (String) auth.getPrincipal();
    }

    /**
     * 获取当前用户的通知列表
     * GET /api/notifications
     */
    @GetMapping
    public ApiResponse<List<NotificationResponse>> getNotifications(Authentication auth) {
        return notificationService.getNotifications(getCurrentUserId(auth));
    }

    /**
     * 获取未读通知数量
     * GET /api/notifications/unread-count
     */
    @GetMapping("/unread-count")
    public ApiResponse<Integer> getUnreadCount(Authentication auth) {
        return notificationService.getUnreadCount(getCurrentUserId(auth));
    }

    /**
     * 标记单条通知为已读
     * PUT /api/notifications/{id}/read
     */
    @PutMapping("/{id}/read")
    public ApiResponse<?> markAsRead(@PathVariable String id) {
        return notificationService.markAsRead(id);
    }

    /**
     * 标记所有通知为已读
     * PUT /api/notifications/read-all
     */
    @PutMapping("/read-all")
    public ApiResponse<?> markAllAsRead(Authentication auth) {
        return notificationService.markAllAsRead(getCurrentUserId(auth));
    }
}
