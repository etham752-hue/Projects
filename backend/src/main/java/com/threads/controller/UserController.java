package com.threads.controller;

import com.threads.dto.ApiResponse;
import com.threads.dto.UserResponse;
import com.threads.service.NotificationService;
import com.threads.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 * 处理用户搜索、关注/取消关注、个人信息查询
 *
 * 接口路径：/api/users
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final NotificationService notificationService;

    public UserController(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    private String getCurrentUserId(Authentication auth) {
        return (String) auth.getPrincipal();
    }

    /**
     * 搜索用户
     * GET /api/users/search?q=关键词
     */
    @GetMapping("/search")
    public ApiResponse<List<UserResponse>> searchUsers(
            @RequestParam String q,
            Authentication auth) {
        return userService.searchUsers(q, getCurrentUserId(auth));
    }

    /**
     * 获取用户个人主页
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUserProfile(
            @PathVariable String id,
            Authentication auth) {
        return userService.getUserProfile(id, getCurrentUserId(auth));
    }

    /**
     * 获取当前登录用户信息
     * GET /api/users/me
     */
    @GetMapping("/me")
    public ApiResponse<UserResponse> getCurrentUser(Authentication auth) {
        String userId = getCurrentUserId(auth);
        return userService.getUserProfile(userId, userId);
    }

    /**
     * 关注用户
     * POST /api/users/{id}/follow
     */
    @PostMapping("/{id}/follow")
    public ApiResponse<?> followUser(@PathVariable String id, Authentication auth) {
        String userId = getCurrentUserId(auth);
        ApiResponse<?> result = userService.followUser(userId, id);
        // 给被关注者发通知
        if (result.isSuccess()) {
            notificationService.createNotification(id, userId, "follow", null, null);
        }
        return result;
    }

    /**
     * 取消关注
     * POST /api/users/{id}/unfollow
     */
    @PostMapping("/{id}/unfollow")
    public ApiResponse<?> unfollowUser(@PathVariable String id, Authentication auth) {
        return userService.unfollowUser(getCurrentUserId(auth), id);
    }

    /**
     * 获取用户的关注列表
     * GET /api/users/{id}/following
     */
    @GetMapping("/{id}/following")
    public ApiResponse<List<UserResponse>> getFollowings(
            @PathVariable String id,
            Authentication auth) {
        return userService.getFollowings(id, getCurrentUserId(auth));
    }
}
