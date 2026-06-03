package com.threads.controller;

import com.threads.dto.ApiResponse;
import com.threads.dto.PostRequest;
import com.threads.dto.PostResponse;
import com.threads.service.NotificationService;
import com.threads.service.PostService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 帖子控制器
 * 处理发帖、点赞、评论、转发、Feed 查询等
 *
 * 接口路径：/api/posts
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final NotificationService notificationService;

    public PostController(PostService postService, NotificationService notificationService) {
        this.postService = postService;
        this.notificationService = notificationService;
    }

    /**
     * 获取当前登录用户 ID（从 JWT Token 中提取）
     */
    private String getCurrentUserId(Authentication auth) {
        return (String) auth.getPrincipal();
    }

    /**
     * 发布新帖子
     * POST /api/posts
     */
    @PostMapping
    public ApiResponse<PostResponse> createPost(
            @Valid @RequestPart("content") PostRequest request,
            @RequestPart(value = "images", required = false) MultipartFile[] images,
            Authentication auth) {
        return postService.createPost(getCurrentUserId(auth), request, images);
    }

    /**
     * 获取帖子详情（含回复链）
     * GET /api/posts/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<?> getPostDetail(@PathVariable String id, Authentication auth) {
        return postService.getPostDetail(id, getCurrentUserId(auth));
    }

    /**
     * 点赞/取消点赞
     * POST /api/posts/{id}/like
     */
    @PostMapping("/{id}/like")
    public ApiResponse<?> toggleLike(@PathVariable String id, Authentication auth) {
        String userId = getCurrentUserId(auth);
        ApiResponse<?> result = postService.toggleLike(userId, id);
        // 如果是点赞成功，给帖子作者发通知
        if (result.isSuccess() && "点赞成功".equals(result.getMessage())) {
            var post = postService.getPostDetail(id, userId);
            if (post.getData() instanceof PostService.PostDetailData detail) {
                notificationService.createNotification(
                    detail.post().getUser().getId(), userId, "like", id, null);
            }
        }
        return result;
    }

    /**
     * 添加评论
     * POST /api/posts/{id}/comments
     */
    @PostMapping("/{id}/comments")
    public ApiResponse<?> addComment(
            @PathVariable String id,
            @RequestBody CommentRequest request,
            Authentication auth) {
        String userId = getCurrentUserId(auth);
        ApiResponse<?> result = postService.addComment(userId, id, request.getContent());
        // 给帖子作者发通知
        if (result.isSuccess()) {
            var post = postService.getPostDetail(id, userId);
            if (post.getData() instanceof PostService.PostDetailData detail) {
                notificationService.createNotification(
                    detail.post().getUser().getId(), userId, "comment", id, request.getContent());
            }
        }
        return result;
    }

    /**
     * 获取帖子的评论列表
     * GET /api/posts/{id}/comments
     */
    @GetMapping("/{id}/comments")
    public ApiResponse<?> getComments(@PathVariable String id) {
        return postService.getComments(id);
    }

    /**
     * 转发帖子
     * POST /api/posts/{id}/repost
     */
    @PostMapping("/{id}/repost")
    public ApiResponse<PostResponse> repost(@PathVariable String id, Authentication auth) {
        String userId = getCurrentUserId(auth);
        ApiResponse<PostResponse> result = postService.repost(userId, id);
        // 给原帖作者发通知
        if (result.isSuccess() && result.getData() != null) {
            notificationService.createNotification(
                result.getData().getUser().getId(), userId, "repost", id, null);
        }
        return result;
    }

    /**
     * 获取关注 Feed（Following 时间线）
     * GET /api/posts/feed/following?page=0&size=20
     */
    @GetMapping("/feed/following")
    public ApiResponse<List<PostResponse>> getFollowingFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication auth) {
        return postService.getFollowingFeed(getCurrentUserId(auth), page, size);
    }

    /**
     * 获取推荐 Feed（For You）
     * GET /api/posts/feed/for-you?page=0&size=20
     */
    @GetMapping("/feed/for-you")
    public ApiResponse<List<PostResponse>> getForYouFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication auth) {
        return postService.getForYouFeed(getCurrentUserId(auth), page, size);
    }

    /**
     * 搜索帖子
     * GET /api/posts/search?q=关键词
     */
    @GetMapping("/search")
    public ApiResponse<List<PostResponse>> searchPosts(
            @RequestParam String q,
            Authentication auth) {
        return postService.searchPosts(q, getCurrentUserId(auth), 0, 20);
    }

    /**
     * 获取指定用户的帖子列表
     * GET /api/posts/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<List<PostResponse>> getUserPosts(
            @PathVariable String userId,
            Authentication auth) {
        return postService.getUserPosts(userId, getCurrentUserId(auth));
    }

    /**
     * 评论请求的内部 DTO
     */
    static class CommentRequest {
        private String content;
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}
