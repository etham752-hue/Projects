package com.threads.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 帖子实体类
 * 支持文本内容、图片、回复链（线程）、转发
 */
@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(length = 2000)
    private String images;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private int likeCount = 0;

    private int commentCount = 0;

    private int repostCount = 0;

    @Column(length = 36)
    private String replyTo;

    @Column(length = 36)
    private String threadRoot;

    @Column(length = 36)
    private String repostOf;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"password", "followers", "following"})
    private User user;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"post"})
    private List<Like> likes = new ArrayList<>();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"post"})
    private List<Comment> comments = new ArrayList<>();

    public Post() {}

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    /** 将数据库中以逗号分隔的图片字符串转为数组 */
    public String[] getImageArray() {
        if (images == null || images.isEmpty()) return new String[0];
        return images.split(",");
    }

    /** 将图片数组转为逗号分隔的字符串存储 */
    public void setImageArray(String[] imageUrls) {
        if (imageUrls == null || imageUrls.length == 0) {
            this.images = null;
        } else {
            this.images = String.join(",", imageUrls);
        }
    }

    // ===== Getters and Setters =====
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    public int getRepostCount() { return repostCount; }
    public void setRepostCount(int repostCount) { this.repostCount = repostCount; }

    public String getReplyTo() { return replyTo; }
    public void setReplyTo(String replyTo) { this.replyTo = replyTo; }

    public String getThreadRoot() { return threadRoot; }
    public void setThreadRoot(String threadRoot) { this.threadRoot = threadRoot; }

    public String getRepostOf() { return repostOf; }
    public void setRepostOf(String repostOf) { this.repostOf = repostOf; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<Like> getLikes() { return likes; }
    public void setLikes(List<Like> likes) { this.likes = likes; }

    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) { this.comments = comments; }
}
