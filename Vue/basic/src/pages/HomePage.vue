<template>
  <div class="home-page">
    <!-- 页面标题 -->
    <div class="page-title">已关注</div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
    </div>

    <!-- 帖子列表 -->
    <div v-else-if="posts.length > 0" class="posts-list">
      <Post v-for="post in posts" :key="post.id" :post="post" />
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="empty-icon">
        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
        <circle cx="9" cy="7" r="4"/>
        <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
        <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
      </svg>
      <p>关注一些人，这里会显示他们的帖子</p>
      <router-link to="/search" class="explore-link">去发现用户</router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { usePostStore } from '@/stores/post'
import Post from '@/components/Post.vue'
import type { Post as PostType } from '@/types/post'
import { toPost } from '@/types/post'
import { getFollowingFeed } from '@/api/posts'

const postStore = usePostStore()
const posts = ref<PostType[]>([])
const loading = ref(true)

onMounted(async () => {
  loading.value = true
  try {
    const data = await getFollowingFeed()
    posts.value = data.map(toPost)
  } catch {
    // 加载失败显示空状态
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.home-page { width: 100%; }

.page-title {
  padding: 16px 20px;
  font-size: 17px;
  font-weight: 700;
  color: var(--text-primary);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  background: var(--bg-primary);
  z-index: 50;
}

.loading-state { display: flex; justify-content: center; padding: 40px; }
.spinner {
  width: 24px; height: 24px;
  border: 3px solid var(--border-color);
  border-top-color: var(--text-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

.empty-state {
  display: flex; flex-direction: column; align-items: center;
  padding: 80px 20px; color: var(--text-muted);
}
.empty-icon { width: 56px; height: 56px; margin-bottom: 16px; opacity: 0.4; }
.empty-state p { font-size: 15px; margin: 0 0 12px 0; }
.explore-link {
  padding: 10px 24px; background: var(--text-primary); color: var(--bg-primary);
  border-radius: 20px; font-size: 14px; font-weight: 600; text-decoration: none;
}
</style>
