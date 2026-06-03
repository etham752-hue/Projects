<template>
  <div class="search-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <svg class="s-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
      </svg>
      <input
        v-model="searchQuery"
        type="text"
        placeholder="搜索帖子和用户..."
        class="search-input"
        @input="handleSearch"
      />
      <button v-if="searchQuery" class="clear-btn" @click="clearSearch">
        <svg viewBox="0 0 24 24" fill="currentColor" width="18" height="18">
          <path d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"/>
        </svg>
      </button>
    </div>

    <!-- 搜索结果 -->
    <div v-if="searchQuery" class="results-area">
      <!-- 用户搜索结果 -->
      <div v-if="userResults.length > 0" class="section">
        <h3 class="section-title">用户</h3>
        <div v-for="u in userResults" :key="u.id" class="user-item">
          <img :src="u.avatar" :alt="u.username" class="user-avatar" />
          <div class="user-detail">
            <span class="user-name">{{ u.username }}</span>
            <span class="user-bio">{{ u.bio?.slice(0, 60) || '' }}</span>
          </div>
          <button
            v-if="u.id !== authStore.user?.id"
            class="follow-toggle"
            :class="{ following: u.isFollowing }"
            @click="handleFollowToggle(u)"
          >
            {{ u.isFollowing ? '已关注' : '关注' }}
          </button>
        </div>
      </div>

      <!-- 帖子搜索结果 -->
      <div v-if="postResults.length > 0" class="section">
        <h3 class="section-title">帖子</h3>
        <Post v-for="post in postResults" :key="post.id" :post="post" />
      </div>

      <!-- 无结果 -->
      <div v-if="searched && userResults.length === 0 && postResults.length === 0" class="empty">
        <p>没有找到相关内容</p>
        <span>试试其他关键词</span>
      </div>
    </div>

    <!-- 搜索建议（未输入时） -->
    <div v-else class="suggestions">
      <h3 class="section-title">热门搜索</h3>
      <div class="tag-list">
        <button v-for="t in hotTags" :key="t" class="tag" @click="searchQuery = t; handleSearch()">
          {{ t }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/user'
import { usePostStore } from '@/stores/post'
import Post from '@/components/Post.vue'
import type { Post as PostType, User } from '@/types/post'

const authStore = useAuthStore()
const userStore = useUserStore()
const postStore = usePostStore()

const searchQuery = ref('')
const userResults = ref<User[]>([])
const postResults = ref<PostType[]>([])
const searched = ref(false)
const hotTags = ['Vue3', '前端', '生活', '美食', '旅行', '健身', '技术']

let debounceTimer: number | null = null

function handleSearch() {
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = window.setTimeout(async () => {
    if (!searchQuery.value.trim()) {
      userResults.value = []
      postResults.value = []
      searched.value = false
      return
    }
    searched.value = true
    // 并行搜索用户和帖子
    const [users, posts] = await Promise.all([
      userStore.searchUsersRemote(searchQuery.value),
      postStore.searchPosts(searchQuery.value)
    ])
    userResults.value = users
    postResults.value = posts
  }, 300)
}

function clearSearch() {
  searchQuery.value = ''
  userResults.value = []
  postResults.value = []
  searched.value = false
}

async function handleFollowToggle(u: User) {
  if (u.isFollowing) {
    await userStore.unfollow(u.id)
  } else {
    await userStore.follow(u.id)
  }
  u.isFollowing = !u.isFollowing
}
</script>

<style scoped>
.search-page { width: 100%; }
.search-bar {
  display: flex; align-items: center; gap: 10px;
  padding: 16px 20px; border-bottom: 1px solid var(--border-color);
  position: sticky; top: 0; background: var(--bg-primary); z-index: 50;
}
.s-icon { width: 20px; height: 20px; color: var(--text-muted); flex-shrink: 0; }
.search-input {
  flex: 1; padding: 10px 0; border: none; background: transparent;
  color: var(--text-primary); font-size: 15px; outline: none; font-family: inherit;
}
.search-input::placeholder { color: var(--text-muted); }
.clear-btn { background: none; border: none; color: var(--text-muted); cursor: pointer; padding: 4px; }
.section { padding: 0; }
.section-title { font-size: 16px; font-weight: 700; color: var(--text-primary); padding: 16px 20px 8px; margin: 0; }
.user-item {
  display: flex; align-items: center; gap: 12px;
  padding: 12px 20px; border-bottom: 1px solid var(--border-color);
}
.user-avatar { width: 40px; height: 40px; border-radius: 50%; object-fit: cover; }
.user-detail { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.user-name { font-size: 14px; font-weight: 600; color: var(--text-primary); }
.user-bio { font-size: 13px; color: var(--text-muted); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.follow-toggle {
  padding: 6px 16px; border: 1px solid var(--text-primary); border-radius: 20px;
  background: transparent; color: var(--text-primary); font-size: 13px; font-weight: 600;
  cursor: pointer; font-family: inherit; white-space: nowrap;
}
.follow-toggle.following { border-color: var(--border-color); color: var(--text-muted); }
.empty { display: flex; flex-direction: column; align-items: center; padding: 60px; color: var(--text-muted); }
.empty p { font-size: 15px; margin: 0 0 4px 0; }
.empty span { font-size: 13px; }
.suggestions { padding: 20px; }
.tag-list { display: flex; flex-wrap: wrap; gap: 8px; }
.tag {
  padding: 8px 16px; border: 1px solid var(--border-color); border-radius: 20px;
  background: var(--bg-secondary); color: var(--text-primary); font-size: 13px;
  cursor: pointer; font-family: inherit; transition: background 0.15s;
}
.tag:hover { background: var(--border-color); }
</style>
