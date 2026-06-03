/**
 * 通知相关 API
 */
import apiClient from './client'
import type { NotificationItem } from '@/stores/notification'

/**
 * 获取通知列表
 */
export async function getNotifications(): Promise<NotificationItem[]> {
  const res = await apiClient.get<any, { success: boolean; data: NotificationItem[] }>(
    '/notifications'
  )
  return res.data || []
}

/**
 * 获取未读通知数
 */
export async function getUnreadCount(): Promise<number> {
  const res = await apiClient.get<any, { success: boolean; data: number }>(
    '/notifications/unread-count'
  )
  return res.data || 0
}

/**
 * 标记单条通知已读
 */
export async function markNotificationRead(id: string): Promise<void> {
  await apiClient.put(`/notifications/${id}/read`)
}

/**
 * 标记所有通知已读
 */
export async function markAllNotificationsRead(): Promise<void> {
  await apiClient.put('/notifications/read-all')
}
