package com.threads.dto;

import java.time.LocalDateTime;

/**
 * 通知响应 DTO
 */
public class NotificationResponse {

    private String id;
    private String type;
    private String postId;
    private String content;
    private boolean read;
    private LocalDateTime createdAt;
    private SenderDTO sender;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public SenderDTO getSender() { return sender; }
    public void setSender(SenderDTO sender) { this.sender = sender; }

    public static class SenderDTO {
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
}
