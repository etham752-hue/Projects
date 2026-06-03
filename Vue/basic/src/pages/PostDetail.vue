<template>
  <div class="post-detail-page">
    <!-- 返回按钮 -->
    <div class="top-bar">
      <button class="back-btn" @click="$router.back()">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="20" height="20">
          <line x1="19" y1="12" x2="5" y2="12"/><polyline points="12 19 5 12 12 5"/>
        </svg>
      </button>
      <h2>帖子</h2>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
    </div>

    <template v-else-if="post">
      <!-- 主帖 -->
      <Post :post="mainPost" />

      <!-- 分割线 -->
      <div v-if="replies.length > 0" class="thread-divider">
        <span>回复 ({{ replies.length }})</span>
      </div>

      <!-- 回复列表（线程） -->
      <div v-if="replies.length > 0" class="replies-section">
        <Post v-for="reply in replies" :key="reply.id" :post="reply" />
      </div>

      <!-- 快捷回复框 -->
      <div class="reply-bar">
        <input
          v-model="replyContent"
          type="text"
          placeholder="发布回复..."
          class="reply-input"
          @keyup.enter="handleReply"
        />
        <button class="reply-btn" :disabled="!replyContent.trim()" @click="handleReply">
          回复
        </button>
      </div>
    </template>

    <div v-else class="empty">
      <p>帖子不存在或已被删除</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { usePostStore } from '@/stores/post'
import { toPost, type Post as PostType } from '@/types/post'
import Post from '@/components/Post.vue'

const route = useRoute()
const postStore = usePostStore()

const loading = ref(true)
const post = ref<any>(null)
const replies = ref<PostType[]>([])
const replyContent = ref('')

const mainPost = computed(() => {
  if (!post.value) return null
  return toPost(post.value)
})

onMounted(async () => {
  const id = route.params.id as string
  loading.value = true
  const result = await postStore.fetchPostDetail(id)
  if (result) {
    post.value = result.post
    replies.value = (result.replies || []).map((r: any) => toPost(r))
  }
  loading.value = false
})

async function handleReply() {
  if (!replyContent.value.trim() || !post.value) return
  await postStore.addPost(replyContent.value, undefined, post.value.id)
  replyContent.value = ''
  // 刷新回复列表
  const result = await postStore.fetchPostDetail(post.value.id)
  if (result) {
    replies.value = (result.replies || []).map((r: any) => toPost(r))
  }
}
</script>

<style scoped>
.post-detail-page { width: 100%; }
.top-bar {
  display: flex; align-items: center; gap: 16px;
  padding: 12px 20px; border-bottom: 1px solid var(--border-color);
  position: sticky; top: 0; background: var(--bg-primary); z-index: 50;
}
.back-btn { background: none; border: none; color: var(--text-primary); cursor: pointer; padding: 4px; }
.top-bar h2 { font-size: 17px; font-weight: 700; color: var(--text-primary); margin: 0; }
.loading { display: flex; justify-content: center; padding: 60px; }
.spinner {
  width: 24px; height: 24px; border: 3px solid var(--border-color);
  border-top-color: var(--text-primary); border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
.thread-divider {
  padding: 16px 20px; border-bottom: 1px solid var(--border-color);
  font-size: 14px; font-weight: 600; color: var(--text-secondary);
}
.reply-bar {
  display: flex; gap: 10px;align-items: center;
  padding: 12px 20px; border-top: 1px solid var(--border-color);
  position: sticky; bottom: 0; background: var(--bg-primary);
}
.reply-input {
  flex: 1; padding: 10px 16px; background: var(--bg-secondary);
  border: 1px solid var(--border-color); border-radius: 20px;
  color: var(--text-primary); font-size: 14px; outline: none; font-family: inherit;
}
.reply-input:focus { border-color: var(--accent-color); }
.reply-btn {
  padding: 10px 20px; background: var(--text-primary); color: var(--bg-primary);
  border: none; border-radius: 20px; font-size: 14px; font-weight: 600;
  cursor: pointer; font-family: inherit;
}
.reply-btn:disabled { opacity: 0.3; cursor: not-allowed; }
.empty { display: flex; justify-content: center; padding: 60px; color: var(--text-muted); }
</style>
