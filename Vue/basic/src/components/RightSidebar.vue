<template>
  <div class="right-sidebar-content">
    <!-- 搜索框 -->
    <div class="search-box" @click="$router.push('/search')">
      <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
      </svg>
      <span class="search-placeholder">搜索用户...</span>
    </div>

    <!-- 推荐关注 -->
    <div class="card">
      <h3 class="card-title">推荐关注</h3>
      <div v-if="suggestedUsers.length > 0" class="user-list">
        <div v-for="u in suggestedUsers" :key="u.id" class="user-row">
          <img :src="u.avatar" :alt="u.username" class="user-avatar" />
          <div class="user-info">
            <span class="user-name">{{ u.username }}</span>
            <span class="user-bio">{{ u.bio?.slice(0, 30) || '' }}</span>
          </div>
          <button
            class="follow-btn"
            :class="{ following: u.isFollowing }"
            @click="handleFollow(u)"
          >
            {{ u.isFollowing ? '已关注' : '关注' }}
          </button>
        </div>
      </div>
      <div v-else class="empty-hint">加载推荐中...</div>
    </div>

    <!-- 热门话题 -->
    <div class="card">
      <h3 class="card-title">热门话题</h3>
      <div class="trend-list">
        <span
          v-for="tag in trends" :key="tag"
          class="trend-item"
          @click="$router.push({ path: '/search', query: { q: tag } })"
        >
          #{{ tag }}
        </span>
      </div>
    </div>

    <div class="footer">
      <span>觅趣 · 学生作业 &copy; 2026</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import type { User } from '@/types/post'

const router = useRouter()
const userStore = useUserStore()
const suggestedUsers = ref<User[]>([])
const trends = ['Vue3', '前端开发', '生活记录', '美食分享', '旅行日记']

onMounted(async () => {
  const results = await userStore.searchUsersRemote('达人')
  suggestedUsers.value = results.slice(0, 5)
})

async function handleFollow(u: User) {
  if (u.isFollowing) {
    await userStore.unfollow(u.id)
  } else {
    await userStore.follow(u.id)
  }
  u.isFollowing = !u.isFollowing
}
</script>

<style scoped>
.right-sidebar-content {
  display: flex; flex-direction: column; gap: 20px;
}

.search-box {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 16px; border: 1px solid var(--border-color);
  border-radius: 24px; background: var(--bg-secondary);
  cursor: pointer; transition: border-color 0.2s;
}
.search-box:hover { border-color: var(--accent-color); }
.search-icon { width: 18px; height: 18px; color: var(--text-muted); }
.search-placeholder { color: var(--text-muted); font-size: 14px; }

.card {
  background: var(--bg-secondary); border-radius: 16px; padding: 20px;
}
.card-title { font-size: 16px; font-weight: 700; color: var(--text-primary); margin: 0 0 16px 0; }

.user-list { display: flex; flex-direction: column; gap: 12px; }
.user-row { display: flex; align-items: center; gap: 10px; }
.user-avatar { width: 36px; height: 36px; border-radius: 50%; object-fit: cover; }
.user-info { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.user-name { font-size: 14px; font-weight: 600; color: var(--text-primary); }
.user-bio { font-size: 12px; color: var(--text-muted); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.follow-btn {
  padding: 6px 16px; border: 1px solid var(--text-primary); border-radius: 20px;
  background: transparent; color: var(--text-primary); font-size: 13px; font-weight: 600;
  cursor: pointer; white-space: nowrap; font-family: inherit; transition: all 0.15s;
}
.follow-btn:hover { background: var(--text-primary); color: var(--bg-primary); }
.follow-btn.following { border-color: var(--border-color); color: var(--text-muted); }

.trend-list { display: flex; flex-wrap: wrap; gap: 8px; }
.trend-item {
  padding: 6px 14px; background: var(--bg-primary); border-radius: 16px;
  font-size: 13px; color: var(--text-secondary); cursor: pointer;
  transition: background 0.15s;
}
.trend-item:hover { background: var(--border-color); }

.empty-hint { text-align: center; color: var(--text-muted); font-size: 13px; padding: 12px 0; }
.footer { font-size: 12px; color: var(--text-muted); text-align: center; padding: 8px 0; }
</style>
