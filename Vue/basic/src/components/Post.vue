<template>
  <article class="post-card">
    <!-- 转发标识 -->
    <div v-if="post.repostedFrom" class="repost-header">
      <svg class="repost-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <polyline points="17 1 21 5 17 9"/><path d="M3 11V9a4 4 0 0 1 4-4h14"/>
        <polyline points="7 23 3 19 7 15"/><path d="M21 13v2a4 4 0 0 1-4 4H3"/>
      </svg>
      <span>{{ post.repostedFrom.username }} 转发了</span>
    </div>

    <!-- 帖子主体 -->
    <div class="post-body">
      <img :src="post.avatar" :alt="post.username" class="user-avatar" />
      <div class="post-main">
        <!-- 头部信息 -->
        <div class="post-header">
          <div class="user-info">
            <router-link :to="`/user/${post.userId}`" class="username">
              {{ post.username }}
            </router-link>
            <span class="time">{{ formatTime(post.createdAt) }}</span>
          </div>
          <button class="menu-btn" title="更多">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <circle cx="12" cy="5" r="1.5"/><circle cx="12" cy="12" r="1.5"/><circle cx="12" cy="19" r="1.5"/>
            </svg>
          </button>
        </div>

        <!-- 回复提示 -->
        <div v-if="post.replyTo" class="reply-indicator">
          <span>回复了此帖子</span>
        </div>

        <!-- 文本内容 -->
        <div class="post-text" v-html="renderedContent"></div>

        <!-- 图片 -->
        <div v-if="post.images && post.images.length > 0" class="images-grid" :class="`grid-${Math.min(post.images.length, 3)}`">
          <div v-for="(img, i) in post.images" :key="i" class="image-wrap">
            <img :src="img" :alt="`图片 ${i + 1}`" loading="lazy" />
          </div>
        </div>

        <!-- 操作栏 -->
        <div class="post-actions">
          <button class="action-btn" :class="{ active: post.isLiked }" @click.stop="handleLike">
            <svg viewBox="0 0 24 24" :fill="post.isLiked ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2">
              <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
            </svg>
            <span>{{ post.likes || '' }}</span>
          </button>

          <button class="action-btn" @click.stop="showComments = !showComments">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
            </svg>
            <span>{{ post.comments.length || '' }}</span>
          </button>

          <button class="action-btn" :class="{ active: post.isReposted }" @click.stop="handleRepost">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="17 1 21 5 17 9"/><path d="M3 11V9a4 4 0 0 1 4-4h14"/>
              <polyline points="7 23 3 19 7 15"/><path d="M21 13v2a4 4 0 0 1-4 4H3"/>
            </svg>
            <span>{{ post.repostCount || '' }}</span>
          </button>

          <button class="action-btn" @click.stop="handleShare">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/>
              <line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/>
            </svg>
          </button>
        </div>

        <!-- 评论区域 -->
        <div v-if="showComments" class="comments-section">
          <div class="comments-list">
            <div v-for="comment in post.comments" :key="comment.id" class="comment-item">
              <img :src="comment.avatar" :alt="comment.username" class="comment-avatar" />
              <div class="comment-body">
                <div class="comment-header">
                  <span class="comment-user">{{ comment.username }}</span>
                  <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
                </div>
                <div class="comment-text">{{ comment.content }}</div>
              </div>
            </div>
          </div>

          <div class="comment-input-row">
            <img :src="currentUserAvatar" alt="" class="comment-avatar" />
            <input
              v-model="newComment"
              type="text"
              placeholder="添加评论..."
              class="comment-input"
              @keyup.enter="handleAddComment"
            />
            <button
              class="comment-submit"
              :disabled="!newComment.trim()"
              @click="handleAddComment"
            >
              发送
            </button>
          </div>
        </div>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { usePostStore } from '@/stores/post'
import { useAuthStore } from '@/stores/auth'
import type { Post } from '@/types/post'

const props = defineProps<{ post: Post }>()

const postStore = usePostStore()
const authStore = useAuthStore()

const showComments = ref(false)
const newComment = ref('')

/** 当前用户头像 */
const currentUserAvatar = computed(() => authStore.user?.avatar || '')

/** 简单的 Markdown 渲染（换行 + 链接） */
const renderedContent = computed(() => {
  let text = props.post.content
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/\n/g, '<br>')
    .replace(/#(\w+)/g, '<span class="hashtag">#$1</span>')
    .replace(/(https?:\/\/[^\s<]+)/g, '<a href="$1" target="_blank" rel="noopener">$1</a>')
  return text
})

function formatTime(date: Date): string {
  const diff = Date.now() - date.getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}m`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}h`
  const days = Math.floor(hours / 24)
  if (days < 7) return `${days}d`
  return date.toLocaleDateString('zh-CN')
}

function handleLike() {
  postStore.toggleLike(props.post.id)
}

function handleRepost() {
  postStore.repost(props.post.id)
}

function handleShare() {
  const url = `${window.location.origin}/post/${props.post.id}`
  navigator.clipboard?.writeText(url)
  alert('链接已复制到剪贴板')
}

function handleAddComment() {
  if (!newComment.value.trim()) return
  postStore.addComment(props.post.id, newComment.value.trim())
  newComment.value = ''
}
</script>

<style scoped>
.post-card {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  transition: background-color 0.15s ease;
}

.post-card:hover {
  background-color: var(--bg-secondary);
}

/* 转发标识 */
.repost-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  margin-left: 48px;
  font-size: 13px;
  color: var(--text-muted);
  font-weight: 500;
}

.repost-icon {
  width: 16px;
  height: 16px;
}

/* 帖子主体 */
.post-body {
  display: flex;
  gap: 12px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.post-main {
  flex: 1;
  min-width: 0;
}

/* 头部 */
.post-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.username {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  text-decoration: none;
}

.username:hover {
  text-decoration: underline;
}

.time {
  font-size: 13px;
  color: var(--text-muted);
}

.menu-btn {
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  padding: 4px;
  border-radius: 50%;
  transition: color 0.15s;
}

.menu-btn:hover {
  color: var(--text-primary);
}

.menu-btn svg {
  width: 18px;
  height: 18px;
}

/* 回复指示器 */
.reply-indicator {
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 4px;
}

/* 文本内容 */
.post-text {
  font-size: 15px;
  line-height: 1.55;
  color: var(--text-primary);
  margin-bottom: 10px;
  word-break: break-word;
}

.post-text :deep(.hashtag) {
  color: var(--accent-color);
  font-weight: 500;
}

.post-text :deep(a) {
  color: var(--accent-color);
  text-decoration: none;
}

.post-text :deep(a:hover) {
  text-decoration: underline;
}

/* 图片网格 */
.images-grid {
  display: grid;
  gap: 4px;
  margin-bottom: 10px;
  border-radius: 12px;
  overflow: hidden;
}

.grid-1 { grid-template-columns: 1fr; }
.grid-2 { grid-template-columns: 1fr 1fr; }
.grid-3 { grid-template-columns: 1fr 1fr 1fr; }

.image-wrap {
  aspect-ratio: 1;
  overflow: hidden;
}

.image-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.image-wrap:hover img {
  transform: scale(1.03);
}

/* 操作栏 */
.post-actions {
  display: flex;
  gap: 4px;
  margin-top: 4px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 12px;
  border: none;
  background: none;
  color: var(--text-muted);
  font-size: 13px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.15s ease;
  font-family: inherit;
}

.action-btn:hover {
  background-color: var(--bg-secondary);
  color: var(--text-primary);
}

.action-btn svg {
  width: 18px;
  height: 18px;
}

.action-btn.active {
  color: #f91880;
}

/* 评论区域 */
.comments-section {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color);
}

.comment-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
}

.comment-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 2px;
}

.comment-user {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
}

.comment-time {
  font-size: 12px;
  color: var(--text-muted);
}

.comment-text {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.4;
}

.comment-input-row {
  display: flex;
  gap: 10px;
  align-items: center;
  padding-top: 12px;
}

.comment-input {
  flex: 1;
  padding: 10px 14px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 20px;
  color: var(--text-primary);
  font-size: 14px;
  outline: none;
  font-family: inherit;
}

.comment-input:focus {
  border-color: var(--accent-color);
}

.comment-submit {
  padding: 8px 16px;
  background: var(--accent-color);
  color: #fff;
  border: none;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  font-family: inherit;
  transition: opacity 0.15s;
}

.comment-submit:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}
</style>
