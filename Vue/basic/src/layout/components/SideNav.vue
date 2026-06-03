<template>
  <div class="nav-container">
    <!-- Logo -->
    <router-link to="/" class="logo-link">
      <svg class="logo-icon" viewBox="0 0 24 24" fill="currentColor">
        <path fill-rule="evenodd" d="M12 0C5.373 0 0 5.373 0 12s5.373 12 12 12 12-5.373 12-12S18.627 0 12 0zm-1.5 5.5a2 2 0 1 1 3 2.122V13.5a1.5 1.5 0 0 1-3 0V7.622A2.001 2.001 0 0 1 10.5 5.5zM12 17.5a1.5 1.5 0 1 0 0 3 1.5 1.5 0 0 0 0-3z" clip-rule="evenodd"/>
      </svg>
      <span class="logo-text">觅趣</span>
    </router-link>

    <!-- 导航项 -->
    <nav class="nav-items">
      <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">
        <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
          <polyline points="9 22 9 12 15 12 15 22"/>
        </svg>
        <span class="nav-label">首页</span>
      </router-link>

      <router-link to="/search" class="nav-item" :class="{ active: $route.path === '/search' }">
        <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <span class="nav-label">搜索</span>
      </router-link>

      <router-link to="/publish" class="nav-item" :class="{ active: $route.path === '/publish' }">
        <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
          <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
        </svg>
        <span class="nav-label">发帖</span>
      </router-link>

      <!-- 通知 -->
      <button class="nav-item notification-btn" @click="toggleNotificationPanel" :class="{ active: showNotifPanel }">
        <div class="icon-wrapper">
          <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
            <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
          </svg>
          <span v-if="unreadCount > 0" class="badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
        </div>
        <span class="nav-label">通知</span>
      </button>

      <router-link to="/person" class="nav-item" :class="{ active: $route.path === '/person' }">
        <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
          <circle cx="12" cy="7" r="4"/>
        </svg>
        <span class="nav-label">个人</span>
      </router-link>
    </nav>

    <!-- 底部操作 -->
    <div class="nav-footer">
      <button class="nav-item theme-btn" @click="toggleTheme">
        <svg v-if="isDark" class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/>
          <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/>
          <line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/>
          <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>
        </svg>
        <svg v-else class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
        </svg>
        <span class="nav-label">{{ isDark ? '日间' : '夜间' }}</span>
      </button>

      <button class="nav-item logout-btn" @click="handleLogout">
        <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/>
          <line x1="21" y1="12" x2="9" y2="12"/>
        </svg>
        <span class="nav-label">退出</span>
      </button>
    </div>

    <!-- 通知浮层 -->
    <Teleport to="body">
      <NotificationPanel v-if="showNotifPanel" @close="showNotifPanel = false" />
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useThemeStore } from '@/stores/theme'
import { useAuthStore } from '@/stores/auth'
import { useNotificationStore } from '@/stores/notification'
import NotificationPanel from '@/components/NotificationPanel.vue'

const router = useRouter()
const themeStore = useThemeStore()
const authStore = useAuthStore()
const notifStore = useNotificationStore()

const isDark = computed(() => themeStore.isDark)
const unreadCount = computed(() => notifStore.unreadCount)
const showNotifPanel = ref(false)

function toggleTheme() { themeStore.toggleTheme() }
function handleLogout() { authStore.logout(); router.push('/login') }
function toggleNotificationPanel() { showNotifPanel.value = !showNotifPanel.value }
</script>

<style scoped>
.nav-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 20px 12px;
}

.logo-link {
  display: flex; align-items: center; gap: 10px;
  text-decoration: none; color: var(--text-primary);
  padding: 12px; margin-bottom: 16px;
}
.logo-icon { width: 32px; height: 32px; }
.logo-text { font-size: 20px; font-weight: 700; letter-spacing: -0.5px; }

.nav-items {
  flex: 1;
  display: flex; flex-direction: column; gap: 4px;
}

.nav-item {
  display: flex; align-items: center; gap: 12px;
  padding: 12px; border-radius: 10px;
  text-decoration: none; color: var(--text-primary);
  font-size: 15px; font-weight: 500;
  transition: background-color 0.15s ease;
  cursor: pointer; border: none; background: none;
  width: 100%; text-align: left; font-family: inherit;
}
.nav-item:hover { background-color: var(--bg-secondary); }
.nav-item.active { font-weight: 700; }

.nav-icon { width: 24px; height: 24px; flex-shrink: 0; }
.nav-label { white-space: nowrap; }

.icon-wrapper { position: relative; display: flex; }
.badge {
  position: absolute; top: -6px; right: -8px;
  min-width: 18px; height: 18px; padding: 0 5px;
  background-color: #f91880; color: #fff;
  font-size: 11px; font-weight: 700; border-radius: 9px;
  display: flex; align-items: center; justify-content: center;
}

.nav-footer {
  border-top: 1px solid var(--border-color);
  padding-top: 8px;
  display: flex; flex-direction: column; gap: 4px;
}
</style>
