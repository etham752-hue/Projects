<template>
  <div class="register-page">
    <div class="register-card">
      <div class="logo-area">
        <div class="logo-circle">T</div>
        <h1>创建账号</h1>
        <p class="tagline">加入觅趣社区</p>
      </div>

      <form @submit.prevent="handleRegister" class="register-form">
        <input v-model="username" type="text" placeholder="用户名" class="input" required minlength="3" />
        <input v-model="email" type="email" placeholder="邮箱地址" class="input" required />
        <input v-model="password" type="password" placeholder="密码（至少6位）" class="input" required minlength="6" />
        <textarea v-model="bio" placeholder="个人简介（可选，最多160字）" class="input bio-input" maxlength="160"></textarea>
        <span class="char-count">{{ bio.length }}/160</span>
        <p v-if="error" class="error-text">{{ error }}</p>
        <button type="submit" class="submit-btn" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </form>

      <p class="switch-text">
        已有账号？<router-link to="/login">立即登录</router-link>
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const username = ref('')
const email = ref('')
const password = ref('')
const bio = ref('')
const loading = ref(false)
const error = ref('')

async function handleRegister() {
  loading.value = true
  error.value = ''
  try {
    const ok = await authStore.register({
      username: username.value,
      email: email.value,
      password: password.value,
      bio: bio.value || undefined
    })
    if (ok) {
      router.push('/')
    } else {
      error.value = '注册失败，请检查输入或更换邮箱'
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--bg-primary);
  padding: 20px;
}
.register-card {
  width: 100%;
  max-width: 380px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}
.logo-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.logo-circle {
  width: 56px; height: 56px; border-radius: 50%;
  background: var(--text-primary); color: var(--bg-primary);
  display: flex; align-items: center; justify-content: center;
  font-size: 24px; font-weight: 900;
}
.logo-area h1 { font-size: 28px; font-weight: 700; color: var(--text-primary); margin: 0; }
.tagline { color: var(--text-muted); font-size: 14px; margin: 0; }
.register-form { width: 100%; display: flex; flex-direction: column; gap: 12px; }
.input {
  width: 100%; padding: 14px 16px;
  border: 1px solid var(--border-color); border-radius: 10px;
  background: var(--bg-secondary); color: var(--text-primary);
  font-size: 15px; outline: none; font-family: inherit;
  transition: border-color 0.2s;
}
.input:focus { border-color: var(--accent-color); }
.bio-input { min-height: 80px; resize: none; }
.char-count { text-align: right; font-size: 12px; color: var(--text-muted); margin-top: -8px; }
.error-text { color: #f91880; font-size: 13px; margin: 0; text-align: center; }
.submit-btn {
  width: 100%; padding: 14px; background: var(--text-primary); color: var(--bg-primary);
  border: none; border-radius: 10px; font-size: 15px; font-weight: 600;
  cursor: pointer; font-family: inherit; transition: opacity 0.2s;
}
.submit-btn:hover:not(:disabled) { opacity: 0.85; }
.submit-btn:disabled { opacity: 0.5; cursor: not-allowed; }
.switch-text { color: var(--text-muted); font-size: 14px; margin: 0; }
.switch-text a { color: var(--text-primary); font-weight: 600; text-decoration: none; }
.switch-text a:hover { text-decoration: underline; }
</style>
