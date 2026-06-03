package com.threads.service;

import com.threads.dto.*;
import com.threads.model.*;
import com.threads.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 帖子服务 — 处理发帖、点赞、评论、转发、Feed 等核心业务
 */
@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;

    private static final String UPLOAD_DIR = "./uploads";

    public PostService(PostRepository postRepository, UserRepository userRepository,
                       LikeRepository likeRepository, CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
    }

    /** 发布新帖子 */
    @Transactional
    public ApiResponse<PostResponse> createPost(String userId, PostRequest request,
                                                 MultipartFile[] images) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return ApiResponse.error("用户不存在");

        Post post = new Post();
        post.setContent(request.getContent());
        post.setUser(user);
        post.setReplyTo(request.getReplyTo());
        post.setRepostOf(request.getRepostOf());

        // 如果是回复帖，设置线程根
        if (request.getReplyTo() != null && !request.getReplyTo().isEmpty()) {
            Post parentPost = postRepository.findById(request.getReplyTo()).orElse(null);
            if (parentPost != null) {
                post.setThreadRoot(
                    parentPost.getThreadRoot() != null ? parentPost.getThreadRoot() : parentPost.getId()
                );
            }
        }

        if (images != null && images.length > 0) {
            post.setImageArray(saveImages(images));
        }

        Post savedPost = postRepository.save(post);
        return ApiResponse.success("发布成功", buildPostResponse(savedPost, userId));
    }

    /** 点赞/取消点赞 */
    @Transactional
    public ApiResponse<?> toggleLike(String userId, String postId) {
        Post post = postRepository.findById(postId).orElse(null);
        if (post == null) return ApiResponse.error("帖子不存在");

        if (likeRepository.existsByUserIdAndPostId(userId, postId)) {
            likeRepository.deleteByUserIdAndPostId(userId, postId);
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            postRepository.save(post);
            return ApiResponse.success("已取消点赞");
        } else {
            User user = userRepository.findById(userId).orElse(null);
            Like like = new Like();
            like.setPost(post);
            like.setUser(user);
            likeRepository.save(like);
            post.setLikeCount(post.getLikeCount() + 1);
            postRepository.save(post);
            return ApiResponse.success("点赞成功");
        }
    }

    /** 添加评论 */
    @Transactional
    public ApiResponse<?> addComment(String userId, String postId, String content) {
        Post post = postRepository.findById(postId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);
        if (post == null || user == null) return ApiResponse.error("帖子或用户不存在");

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setPost(post);
        comment.setUser(user);
        commentRepository.save(comment);
        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);

        return ApiResponse.success("评论成功");
    }

    /** 转发帖子 */
    @Transactional
    public ApiResponse<PostResponse> repost(String userId, String postId) {
        Post originalPost = postRepository.findById(postId).orElse(null);
        if (originalPost == null) return ApiResponse.error("原帖不存在");

        boolean alreadyReposted = postRepository.findAll().stream()
                .anyMatch(p -> postId.equals(p.getRepostOf()) && userId.equals(p.getUser().getId()));
        if (alreadyReposted) return ApiResponse.error("你已经转发过这篇帖子了");

        User user = userRepository.findById(userId).orElse(null);
        Post repost = new Post();
        repost.setContent(originalPost.getContent());
        repost.setImages(originalPost.getImages());
        repost.setRepostOf(postId);
        repost.setUser(user);

        Post savedRepost = postRepository.save(repost);
        originalPost.setRepostCount(originalPost.getRepostCount() + 1);
        postRepository.save(originalPost);

        return ApiResponse.success("转发成功", buildPostResponse(savedRepost, userId));
    }

    /** 获取帖子详情（含回复链） */
    public ApiResponse<?> getPostDetail(String postId, String currentUserId) {
        Post post = postRepository.findById(postId).orElse(null);
        if (post == null) return ApiResponse.error("帖子不存在");

        PostResponse postResponse = buildPostResponse(post, currentUserId);

        List<PostResponse> replies = new ArrayList<>();
        String threadRoot = post.getThreadRoot() != null ? post.getThreadRoot() : post.getId();
        List<Post> threadPosts = postRepository.findThreadReplies(threadRoot);
        for (Post reply : threadPosts) {
            if (!reply.getId().equals(postId)) {
                replies.add(buildPostResponse(reply, currentUserId));
            }
        }

        return ApiResponse.success("success", new PostDetailData(postResponse, replies));
    }

    /** 关注 Feed */
    public ApiResponse<List<PostResponse>> getFollowingFeed(String userId, int page, int size) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return ApiResponse.error("用户不存在");

        List<String> followingIds = userRepository.findFollowingByUserId(userId)
                .stream().map(User::getId).collect(Collectors.toList());
        if (followingIds.isEmpty()) return ApiResponse.success("success", List.of());

        List<Post> posts = postRepository.findFollowingFeed(followingIds, PageRequest.of(page, size));
        List<PostResponse> responses = posts.stream()
                .map(p -> buildPostResponse(p, userId)).collect(Collectors.toList());
        return ApiResponse.success("success", responses);
    }

    /** 推荐 Feed */
    public ApiResponse<List<PostResponse>> getForYouFeed(String userId, int page, int size) {
        List<Post> posts = postRepository.findForYouFeed(PageRequest.of(page, size));
        List<PostResponse> responses = posts.stream()
                .map(p -> buildPostResponse(p, userId)).collect(Collectors.toList());
        return ApiResponse.success("success", responses);
    }

    /** 搜索帖子 */
    public ApiResponse<List<PostResponse>> searchPosts(String query, String userId, int page, int size) {
        if (query == null || query.trim().isEmpty()) return ApiResponse.success("success", List.of());
        List<Post> posts = postRepository.searchPosts(query.trim(), PageRequest.of(page, size));
        List<PostResponse> responses = posts.stream()
                .map(p -> buildPostResponse(p, userId)).collect(Collectors.toList());
        return ApiResponse.success("success", responses);
    }

    /** 获取用户帖子 */
    public ApiResponse<List<PostResponse>> getUserPosts(String profileUserId, String currentUserId) {
        List<Post> posts = postRepository.findByUserIdOrderByCreatedAtDesc(profileUserId);
        List<PostResponse> responses = posts.stream()
                .map(p -> buildPostResponse(p, currentUserId)).collect(Collectors.toList());
        return ApiResponse.success("success", responses);
    }

    /** 获取评论列表 */
    public ApiResponse<List<CommentResponse>> getComments(String postId) {
        List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
        List<CommentResponse> responses = comments.stream().map(c -> {
            CommentResponse r = new CommentResponse();
            r.setId(c.getId());
            r.setContent(c.getContent());
            r.setCreatedAt(c.getCreatedAt());
            r.setLikeCount(c.getLikeCount());
            CommentResponse.UserDTO ud = new CommentResponse.UserDTO();
            ud.setId(c.getUser().getId());
            ud.setUsername(c.getUser().getUsername());
            ud.setAvatar(c.getUser().getAvatar());
            r.setUser(ud);
            return r;
        }).collect(Collectors.toList());
        return ApiResponse.success("success", responses);
    }

    // ===== 私有辅助方法 =====

    private PostResponse buildPostResponse(Post post, String currentUserId) {
        PostResponse resp = new PostResponse();
        resp.setId(post.getId());
        resp.setContent(post.getContent());
        resp.setImages(post.getImageArray());
        resp.setCreatedAt(post.getCreatedAt());
        resp.setLikeCount(post.getLikeCount());
        resp.setCommentCount(post.getCommentCount());
        resp.setRepostCount(post.getRepostCount());
        resp.setLiked(currentUserId != null &&
                likeRepository.existsByUserIdAndPostId(currentUserId, post.getId()));
        resp.setReplyTo(post.getReplyTo());
        resp.setThreadRoot(post.getThreadRoot());
        resp.setRepostOf(post.getRepostOf());

        // 用户信息
        PostResponse.UserDTO ud = new PostResponse.UserDTO();
        ud.setId(post.getUser().getId());
        ud.setUsername(post.getUser().getUsername());
        ud.setAvatar(post.getUser().getAvatar());
        resp.setUser(ud);

        // 转发来源信息
        if (post.getRepostOf() != null) {
            Post original = postRepository.findById(post.getRepostOf()).orElse(null);
            if (original != null) {
                PostResponse.RepostedFromDTO rfd = new PostResponse.RepostedFromDTO();
                rfd.setUserId(original.getUser().getId());
                rfd.setUsername(original.getUser().getUsername());
                rfd.setAvatar(original.getUser().getAvatar());
                resp.setRepostedFrom(rfd);
            }
        }
        return resp;
    }

    private String[] saveImages(MultipartFile[] files) {
        List<String> urls = new ArrayList<>();
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
            for (MultipartFile file : files) {
                if (file.isEmpty()) continue;
                String originalName = file.getOriginalFilename();
                String extension = "";
                if (originalName != null && originalName.contains(".")) {
                    extension = originalName.substring(originalName.lastIndexOf("."));
                }
                String filename = UUID.randomUUID().toString() + extension;
                Path filePath = uploadPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath);
                urls.add("/uploads/" + filename);
            }
        } catch (IOException e) {
            throw new RuntimeException("图片上传失败: " + e.getMessage());
        }
        return urls.toArray(new String[0]);
    }

    public record PostDetailData(PostResponse post, List<PostResponse> replies) {}
}
