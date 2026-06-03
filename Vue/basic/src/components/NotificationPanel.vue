<template>
  <div class="overlay" @click.self="$emit('close')">
    <div class="notification-panel">
      <div class="panel-header">
        <h3>通知</h3>
        <button class="mark-all-btn" @click="handleMarkAll">全部已读</button>
        <button class="close-btn" @click="$emit('close')">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
          </svg>
        </button>
      </div>

      <div class="notif-list">
        <div v-if="notifications.length === 0" class="empty">
          <span>暂无通知</span>
        </div>
        <div
          v-for="n in notifications"
          :key="n.id"
          class="notif-item"
          :class="{ unread: !n.read }"
          @click="handleClick(n)"
        >
          <img :src="n.sender.avatar" :alt="n.sender.username" class="notif-avatar" />
          <div class="notif-content">
            <div class="notif-text">
              <strong>{{ n.sender.username }}</strong>
              {{ getNotifText(n.type) }}
              <span v-if="n.content" class="notif-detail">"{{ n.content.slice(0, 50) }}"</span>
            </div>
            <span class="notif-time">{{ formatTime(n.createdAt) }}</span>
          </div>
          <span v-if="!n.read" class="unread-dot"></span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useNotificationStore, type NotificationItem } from '@/stores/notification'

defineEmits<{ close: [] }>()

const router = useRouter()
const notifStore = useNotificationStore()
const notifications = computed(() => notifStore.notifications)

function getNotifText(type: string): string {
  const map: Record<string, string> = {
    like: '赞了你的帖子',
    comment: '评论了你的帖子',
    follow: '关注了你',
    reply: '回复了你',
    repost: '转发了你的帖子'
  }
  return map[type] || '与你互动了'
}

function formatTime(dateStr: string): string {
  const diff = Date.now() - new Date(dateStr).getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}小时前`
  const days = Math.floor(hours / 24)
  if (days < 7) return `${days}天前`
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

async function handleClick(n: NotificationItem) {
  await notifStore.markAsRead(n.id)
  if (n.postId) {
    router.push(`/post/${n.postId}`)
  } else {
    router.push(`/user/${n.sender.id}`)
  }
}

async function handleMarkAll() {
  await notifStore.markAllAsRead()
}
</script>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding-top: 60px;
}

.notification-panel {
  width: 400px;
  max-height: 600px;
  background: var(--bg-primary);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0,0,0,0.3);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
}

.panel-header h3 {
  flex: 1;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
}

.mark-all-btn {
  font-size: 13px;
  color: var(--accent-color);
  background: none;
  border: none;
  cursor: pointer;
  font-weight: 500;
  font-family: inherit;
}

.close-btn {
  background: none;
  border: none;
  color: var(--text-primary);
  cursor: pointer;
  padding: 4px;
}

.close-btn svg {
  width: 20px;
  height: 20px;
}

.notif-list {
  flex: 1;
  overflow-y: auto;
}

.notif-item {
  display: flex;
  gap: 12px;
  padding: 14px 20px;
  cursor: pointer;
  transition: background-color 0.15s;
  border-bottom: 1px solid var(--border-color);
}

.notif-item:hover {
  background: var(--bg-secondary);
}

.notif-item.unread {
  background: var(--bg-secondary);
}

.notif-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.notif-content {
  flex: 1;
  min-width: 0;
}

.notif-text {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.4;
  margin-bottom: 4px;
}

.notif-detail {
  color: var(--text-muted);
  font-style: italic;
}

.notif-time {
  font-size: 12px;
  color: var(--text-muted);
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--accent-color);
  flex-shrink: 0;
  margin-top: 16px;
}

.empty {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 20px;
  color: var(--text-muted);
  font-size: 14px;
}
</style>
