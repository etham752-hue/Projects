package com.threads.repository;

import com.threads.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * 点赞数据访问层
 */
@Repository
public interface LikeRepository extends JpaRepository<Like, String> {

    /** 根据用户和帖子查找点赞记录 */
    Optional<Like> findByUserIdAndPostId(String userId, String postId);

    /** 检查用户是否已点赞某帖子 */
    boolean existsByUserIdAndPostId(String userId, String postId);

    /** 统计帖子的点赞数 */
    int countByPostId(String postId);

    /** 删除用户对某帖子的点赞 */
    void deleteByUserIdAndPostId(String userId, String postId);
}
