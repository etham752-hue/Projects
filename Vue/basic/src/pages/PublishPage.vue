<template>
  <div class="publish-page">
    <!-- 顶部栏 -->
    <div class="publish-topbar">
      <button class="cancel-btn" @click="handleCancel">取消</button>
      <h2>新帖子</h2>
      <button class="submit-btn" :disabled="!canPost" @click="handlePublish">
        {{ publishing ? '发布中...' : '发布' }}
      </button>
    </div>

    <!-- 内容区 -->
    <div class="publish-body">
      <div class="user-row">
        <img :src="authStore.user?.avatar" :alt="authStore.user?.username" class="avatar" />
        <span class="username">{{ authStore.user?.username }}</span>
      </div>

      <textarea
        v-model="content"
        placeholder="分享你的想法..."
        class="content-area"
        maxlength="2000"
        autofocus
      ></textarea>

      <div class="char-count" :class="{ warning: content.length > 1800 }">
        {{ content.length }}/2000
      </div>

      <!-- 图片预览 -->
      <div v-if="imagePreviews.length > 0" class="image-grid">
        <div v-for="(url, i) in imagePreviews" :key="i" class="image-item">
          <img :src="url" alt="preview" />
          <button class="remove-btn" @click="removeImage(i)">
            <svg viewBox="0 0 24 24" fill="currentColor" width="16" height="16">
              <path d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"/>
            </svg>
          </button>
        </div>
      </div>

      <!-- 添加图片按钮 -->
      <div class="toolbar">
        <button class="tool-btn" @click="triggerImageInput">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="20" height="20">
            <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
            <circle cx="8.5" cy="8.5" r="1.5"/>
            <polyline points="21 15 16 10 5 21"/>
          </svg>
          <span>图片</span>
        </button>
        <input
          ref="fileInput"
          type="file"
          accept="image/*"
          multiple
          hidden
          @change="onFilesSelected"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { usePostStore } from '@/stores/post'

const router = useRouter()
const authStore = useAuthStore()
const postStore = usePostStore()

const content = ref('')
const files = ref<File[]>([])
const imagePreviews = ref<string[]>([])
const fileInput = ref<HTMLInputElement | null>(null)
const publishing = ref(false)

const canPost = computed(() => content.value.trim().length > 0 || files.value.length > 0)

function triggerImageInput() { fileInput.value?.click() }

function onFilesSelected(e: Event) {
  const target = e.target as HTMLInputElement
  if (target.files) {
    Array.from(target.files).forEach(file => {
      if (files.value.length >= 4) return // 最多4张
      files.value.push(file)
      imagePreviews.value.push(URL.createObjectURL(file))
    })
  }
  target.value = '' // 允许重复选同一文件
}

function removeImage(i: number) {
  files.value.splice(i, 1)
  imagePreviews.value.splice(i, 1)
}

function handleCancel() {
  if (content.value.trim() || files.value.length > 0) {
    if (!confirm('确定要放弃编辑吗？')) return
  }
  router.back()
}

async function handlePublish() {
  if (!canPost.value || publishing.value) return
  publishing.value = true
  try {
    await postStore.addPost(content.value, files.value.length > 0 ? files.value : undefined)
    router.push('/')
  } finally {
    publishing.value = false
  }
}
</script>

<style scoped>
.publish-page { width: 100%; }
.publish-topbar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 20px; border-bottom: 1px solid var(--border-color);
  position: sticky; top: 0; background: var(--bg-primary); z-index: 50;
}
.cancel-btn { background: none; border: none; color: var(--text-primary); font-size: 15px; cursor: pointer; font-family: inherit; }
.publish-topbar h2 { font-size: 17px; font-weight: 700; color: var(--text-primary); margin: 0; }
.submit-btn {
  padding: 8px 20px; background: var(--text-primary); color: var(--bg-primary);
  border: none; border-radius: 20px; font-size: 14px; font-weight: 600;
  cursor: pointer; font-family: inherit; transition: opacity 0.15s;
}
.submit-btn:hover:not(:disabled) { opacity: 0.85; }
.submit-btn:disabled { opacity: 0.3; cursor: not-allowed; }
.publish-body { padding: 20px; }
.user-row { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.avatar { width: 40px; height: 40px; border-radius: 50%; object-fit: cover; }
.username { font-size: 15px; font-weight: 600; color: var(--text-primary); }
.content-area {
  width: 100%; min-height: 200px; border: none; background: transparent;
  color: var(--text-primary); font-size: 18px; line-height: 1.6;
  resize: none; outline: none; font-family: inherit;
}
.content-area::placeholder { color: var(--text-muted); }
.char-count { text-align: right; font-size: 12px; color: var(--text-muted); margin-bottom: 12px; }
.char-count.warning { color: #f91880; }
.image-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; margin-bottom: 16px; }
.image-item { position: relative; aspect-ratio: 1; border-radius: 10px; overflow: hidden; }
.image-item img { width: 100%; height: 100%; object-fit: cover; }
.remove-btn {
  position: absolute; top: 8px; right: 8px;
  background: rgba(0,0,0,0.6); border: none; color: #fff;
  width: 28px; height: 28px; border-radius: 50%;
  cursor: pointer; display: flex; align-items: center; justify-content: center;
}
.toolbar { border-top: 1px solid var(--border-color); padding-top: 12px; }
.tool-btn {
  display: flex; align-items: center; gap: 8px; padding: 10px 16px;
  border: 1px solid var(--border-color); border-radius: 20px;
  background: var(--bg-secondary); color: var(--text-primary);
  font-size: 14px; cursor: pointer; font-family: inherit;
  transition: background 0.15s;
}
.tool-btn:hover { background: var(--border-color); }
</style>
