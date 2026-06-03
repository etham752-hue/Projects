package com.threads.repository;

import com.threads.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 评论数据访问层
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, String> {

    /** 获取帖子的所有评论（按时间正序） */
    List<Comment> findByPostIdOrderByCreatedAtAsc(String postId);

    /** 统计帖子的评论数 */
    int countByPostId(String postId);
}
