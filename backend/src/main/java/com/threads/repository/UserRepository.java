package com.threads.repository;

import com.threads.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问层
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /** 根据邮箱查找用户（登录用） */
    Optional<User> findByEmail(String email);

    /** 根据用户名查找用户 */
    Optional<User> findByUsername(String username);

    /** 检查邮箱是否已被注册 */
    boolean existsByEmail(String email);

    /** 检查用户名是否已被占用 */
    boolean existsByUsername(String username);

    /** 搜索用户（按用户名或简介模糊匹配） */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(u.bio) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<User> searchUsers(@Param("query") String query);

    /** 获取用户关注列表 */
    @Query("SELECT u.following FROM User u WHERE u.id = :userId")
    List<User> findFollowingByUserId(@Param("userId") String userId);
}
