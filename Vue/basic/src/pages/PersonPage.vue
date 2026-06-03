<template>
  <div class="person-page">
    <!-- 骨架加载 -->
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
    </div>

    <template v-else-if="profile">
      <!-- 封面 + 头像 -->
      <div class="profile-header">
        <div class="cover-bg"></div>
        <div class="avatar-row">
          <img :src="profile.avatar" :alt="profile.username" class="profile-avatar" />
        </div>
        <div class="profile-details">
          <h1 class="display-name">{{ profile.username }}</h1>
          <p class="bio-text">{{ profile.bio || '暂无简介' }}</p>

          <!-- 统计数据 -->
          <div class="stats-row">
            <span class="stat"><strong>{{ profile.followers }}</strong> 粉丝</span>
            <span class="stat"><strong>{{ profile.following }}</strong> 关注</span>
          </div>

          <!-- 如果查看的不是自己的主页，显示关注按钮 -->
          <div v-if="profile.id !== authStore.user?.id" class="action-row">
            <button
              class="follow-btn"
              :class="{ following: profile.isFollowing }"
              @click="handleFollowToggle"
            >
              {{ profile.isFollowing ? '已关注' : '关注' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 帖子列表 -->
      <div class="posts-section">
        <div v-if="userPosts.length > 0">
          <Post v-for="post in userPosts" :key="post.id" :post="post" />
        </div>
        <div v-else class="empty">
          <p>还没有发布任何帖子</p>
        </div>
      </div>
    </template>

    <!-- 用户不存在 -->
    <div v-else class="empty">
      <p>用户不存在</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/user'
import { usePostStore } from '@/stores/post'
import Post from '@/components/Post.vue'
import type { User, Post as PostType } from '@/types/post'

const route = useRoute()
const authStore = useAuthStore()
const userStore = useUserStore()
const postStore = usePostStore()

const profile = ref<User | null>(null)
const userPosts = ref<PostType[]>([])
const loading = ref(true)

onMounted(async () => {
  loading.value = true
  // 优先从路由参数获取用户 ID，否则用当前登录用户
  const targetId = (route.params.id as string) || authStore.user?.id
  if (!targetId) {
    loading.value = false
    return
  }

  profile.value = await userStore.fetchUserProfile(targetId)
  if (profile.value) {
    userPosts.value = await postStore.fetchUserPosts(targetId)
  }
  loading.value = false
})

async function handleFollowToggle() {
  if (!profile.value) return
  if (profile.value.isFollowing) {
    await userStore.unfollow(profile.value.id)
    profile.value.isFollowing = false
    profile.value.followers--
  } else {
    await userStore.follow(profile.value.id)
    profile.value.isFollowing = true
    profile.value.followers++
  }
}
</script>

<style scoped>
.person-page { width: 100%; }
.loading { display: flex; justify-content: center; padding: 60px; }
.spinner {
  width: 24px; height: 24px; border: 3px solid var(--border-color);
  border-top-color: var(--text-primary); border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
.profile-header { position: relative; }
.cover-bg {
  height: 120px;
  background: linear-gradient(135deg, #a8a8a8 0%, #4a4a4a 100%);
}
.avatar-row {
  display: flex; justify-content: center;
  margin-top: -50px; margin-bottom: 12px;
}
.profile-avatar {
  width: 96px; height: 96px; border-radius: 50%;
  border: 4px solid var(--bg-primary); object-fit: cover; background: var(--bg-secondary);
}
.profile-details { text-align: center; padding: 0 20px 20px; }
.display-name { font-size: 22px; font-weight: 700; color: var(--text-primary); margin: 0 0 6px 0; }
.bio-text { font-size: 14px; color: var(--text-secondary); margin: 0 0 12px 0; line-height: 1.4; }
.stats-row { display: flex; justify-content: center; gap: 24px; margin-bottom: 12px; }
.stat { font-size: 14px; color: var(--text-secondary); }
.stat strong { color: var(--text-primary); }
.action-row { margin-top: 4px; }
.follow-btn {
  padding: 8px 24px; border: 1px solid var(--text-primary); border-radius: 20px;
  background: transparent; color: var(--text-primary); font-size: 14px; font-weight: 600;
  cursor: pointer; font-family: inherit; transition: all 0.15s;
}
.follow-btn:hover { background: var(--text-primary); color: var(--bg-primary); }
.follow-btn.following { border-color: var(--border-color); color: var(--text-muted); }
.posts-section { border-top: 1px solid var(--border-color); }
.empty { display: flex; justify-content: center; padding: 60px; color: var(--text-muted); }
</style>
