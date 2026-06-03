package com.threads.repository;

import com.threads.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 通知数据访问层
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    /**
     * 获取用户的通知列表（按时间倒序，最新的在前）
     */
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(String recipientId);

    /**
     * 获取用户的未读通知数量
     */
    int countByRecipientIdAndIsReadFalse(String recipientId);

    /**
     * 标记用户所有通知为已读
     */
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(
        "UPDATE Notification n SET n.isRead = true WHERE n.recipient.id = :userId")
    void markAllAsRead(String userId);
}
