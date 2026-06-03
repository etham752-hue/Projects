/**
 * 应用入口文件
 * 初始化 Vue 应用、Pinia 状态管理、Vue Router
 */
import { createApp } from 'vue'
import App from './App.vue'
import { createPinia } from 'pinia'
import router from './router'
import { useAuthStore } from './stores/auth'
import { useThemeStore } from './stores/theme'
import { useNotificationStore } from './stores/notification'
import './style.css'

const app = createApp(App)

// 注册插件
app.use(createPinia())
app.use(router)

app.mount('#app')

// ===== 应用初始化 =====
const authStore = useAuthStore()
const themeStore = useThemeStore()

// 1. 自动登录（从 localStorage 恢复 Token）
authStore.autoLogin().then(() => {
  // 2. 登录成功后启动通知轮询
  if (authStore.isLoggedIn) {
    const notifStore = useNotificationStore()
    notifStore.startPolling()
  }
})

// 3. 加载主题设置
themeStore.loadTheme()
