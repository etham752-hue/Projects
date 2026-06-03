package com.threads.dto;

import java.time.LocalDateTime;

/**
 * 帖子响应 DTO
 */
public class PostResponse {

    private String id;
    private String content;
    private String[] images;
    private LocalDateTime createdAt;
    private int likeCount;
    private int commentCount;
    private int repostCount;
    private boolean liked;
    private boolean reposted;
    private String replyTo;
    private String threadRoot;
    private String repostOf;
    private RepostedFromDTO repostedFrom;
    private UserDTO user;

    // ===== Getters and Setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String[] getImages() { return images; }
    public void setImages(String[] images) { this.images = images; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    public int getRepostCount() { return repostCount; }
    public void setRepostCount(int repostCount) { this.repostCount = repostCount; }

    public boolean isLiked() { return liked; }
    public void setLiked(boolean liked) { this.liked = liked; }

    public boolean isReposted() { return reposted; }
    public void setReposted(boolean reposted) { this.reposted = reposted; }

    public String getReplyTo() { return replyTo; }
    public void setReplyTo(String replyTo) { this.replyTo = replyTo; }

    public String getThreadRoot() { return threadRoot; }
    public void setThreadRoot(String threadRoot) { this.threadRoot = threadRoot; }

    public String getRepostOf() { return repostOf; }
    public void setRepostOf(String repostOf) { this.repostOf = repostOf; }

    public RepostedFromDTO getRepostedFrom() { return repostedFrom; }
    public void setRepostedFrom(RepostedFromDTO repostedFrom) { this.repostedFrom = repostedFrom; }

    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }

    // ===== Inner classes =====
    public static class UserDTO {
        private String id;
        private String username;
        private String avatar;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }
    }

    public static class RepostedFromDTO {
        private String userId;
        private String username;
        private String avatar;

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }
    }
}
