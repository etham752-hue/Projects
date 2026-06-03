/**
 * 通知 Store — 管理通知列表和轮询
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as notifApi from '@/api/notifications'

export interface NotificationItem {
  id: string
  type: 'like' | 'comment' | 'follow' | 'reply' | 'repost'
  postId: string | null
  content: string | null
  read: boolean
  createdAt: string
  sender: {
    id: string
    username: string
    avatar: string
  }
}

export const useNotificationStore = defineStore('notifications', () => {
  const notifications = ref<NotificationItem[]>([])
  let pollTimer: number | null = null

  const unreadCount = computed(() =>
    notifications.value.filter(n => !n.read).length
  )

  /** 获取通知列表 */
  async function fetchNotifications() {
    try {
      notifications.value = await notifApi.getNotifications()
    } catch {
      // 静默失败
    }
  }

  /** 获取未读数量 */
  async function fetchUnreadCount(): Promise<number> {
    try {
      return await notifApi.getUnreadCount()
    } catch {
      return 0
    }
  }

  /** 开始轮询（每30秒查询一次） */
  function startPolling() {
    if (pollTimer) return
    fetchNotifications()
    fetchUnreadCount()
    pollTimer = window.setInterval(() => {
      fetchNotifications()
    }, 10000)  // 10秒轮询
  }

  /** 停止轮询 */
  function stopPolling() {
    if (pollTimer) {
      clearInterval(pollTimer)
      pollTimer = null
    }
  }

  /** 标记单条已读 */
  async function markAsRead(id: string) {
    try {
      await notifApi.markNotificationRead(id)
      const n = notifications.value.find(x => x.id === id)
      if (n) n.read = true
    } catch {
      // 静默失败
    }
  }

  /** 全部标记已读 */
  async function markAllAsRead() {
    try {
      await notifApi.markAllNotificationsRead()
      notifications.value.forEach(n => n.read = true)
    } catch {
      // 静默失败
    }
  }

  return {
    notifications,
    unreadCount,
    fetchNotifications,
    fetchUnreadCount,
    startPolling,
    stopPolling,
    markAsRead,
    markAllAsRead
  }
})
