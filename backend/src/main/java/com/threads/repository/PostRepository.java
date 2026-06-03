package com.threads.repository;

import com.threads.model.Post;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 帖子数据访问层
 */
@Repository
public interface PostRepository extends JpaRepository<Post, String> {

    /**
     * 获取指定用户的帖子列表（按时间倒序）
     */
    List<Post> findByUserIdOrderByCreatedAtDesc(String userId);

    /**
     * 获取关注用户的帖子 Feed（按时间倒序）
     * 查询所有当前用户关注的人发表的帖子
     */
    @Query("SELECT p FROM Post p WHERE p.user.id IN :followingIds " +
           "AND p.replyTo IS NULL ORDER BY p.createdAt DESC")
    List<Post> findFollowingFeed(@Param("followingIds") List<String> followingIds, Pageable pageable);

    /**
     * 获取推荐 Feed（按点赞数降序，简单推荐算法）
     */
    @Query("SELECT p FROM Post p WHERE p.replyTo IS NULL " +
           "ORDER BY p.likeCount DESC, p.createdAt DESC")
    List<Post> findForYouFeed(Pageable pageable);

    /**
     * 获取帖子的所有回复（线程对话链）
     */
    @Query("SELECT p FROM Post p WHERE p.threadRoot = :threadRootId " +
           "ORDER BY p.createdAt ASC")
    List<Post> findThreadReplies(@Param("threadRootId") String threadRootId);

    /**
     * 搜索帖子（按内容模糊匹配）
     */
    @Query("SELECT p FROM Post p WHERE " +
           "LOWER(p.content) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY p.createdAt DESC")
    List<Post> searchPosts(@Param("query") String query, Pageable pageable);
}
