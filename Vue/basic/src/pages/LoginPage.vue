<template>
  <div class="login-page">
    <div class="login-card">
      <!-- Logo -->
      <div class="logo-area">
        <div class="logo-circle">T</div>
        <h1>觅趣</h1>
        <p class="tagline">加入对话，分享你的想法</p>
      </div>

      <!-- 登录表单 -->
      <form @submit.prevent="handleLogin" class="login-form">
        <input
          v-model="email"
          type="email"
          placeholder="邮箱地址"
          class="input"
          required
          autocomplete="email"
        />
        <input
          v-model="password"
          type="password"
          placeholder="密码"
          class="input"
          required
          autocomplete="current-password"
        />
        <p v-if="error" class="error-text">{{ error }}</p>
        <button type="submit" class="submit-btn" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <!-- 分割线 -->
      <div class="divider"><span>或</span></div>

      <!-- 演示账号提示 -->
      <div class="demo-box">
        <p><strong>演示账号</strong></p>
        <code>user@example.com / password</code>
      </div>

      <!-- 注册入口 -->
      <p class="switch-text">
        还没有账号？
        <router-link to="/register">立即注册</router-link>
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

const email = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')

async function handleLogin() {
  loading.value = true
  error.value = ''
  try {
    const ok = await authStore.login(email.value, password.value)
    if (ok) {
      router.push('/')
    } else {
      error.value = '邮箱或密码错误，请重试'
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--bg-primary);
  padding: 20px;
}

.login-card {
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
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--text-primary);
  color: var(--bg-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 900;
}

.logo-area h1 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
}

.tagline {
  color: var(--text-muted);
  font-size: 14px;
  margin: 0;
}

.login-form {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.input {
  width: 100%;
  padding: 14px 16px;
  border: 1px solid var(--border-color);
  border-radius: 10px;
  background: var(--bg-secondary);
  color: var(--text-primary);
  font-size: 15px;
  outline: none;
  transition: border-color 0.2s;
  font-family: inherit;
}

.input:focus {
  border-color: var(--accent-color);
}

.error-text {
  color: #f91880;
  font-size: 13px;
  margin: 0;
  text-align: center;
}

.submit-btn {
  width: 100%;
  padding: 14px;
  background: var(--text-primary);
  color: var(--bg-primary);
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  font-family: inherit;
  transition: opacity 0.2s;
}

.submit-btn:hover:not(:disabled) {
  opacity: 0.85;
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.divider {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 16px;
  color: var(--text-muted);
  font-size: 13px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-color);
}

.demo-box {
  width: 100%;
  text-align: center;
  padding: 12px;
  background: var(--bg-secondary);
  border-radius: 10px;
  border: 1px solid var(--border-color);
}

.demo-box p {
  margin: 0 0 4px 0;
  color: var(--text-primary);
  font-size: 13px;
}

.demo-box code {
  font-size: 12px;
  color: var(--accent-color);
  font-weight: 500;
}

.switch-text {
  color: var(--text-muted);
  font-size: 14px;
  margin: 0;
}

.switch-text a {
  color: var(--text-primary);
  font-weight: 600;
  text-decoration: none;
}

.switch-text a:hover {
  text-decoration: underline;
}
</style>
