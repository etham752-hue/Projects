# Vue Threads 项目分析

## 项目概述

这是一个基于 **Vue 3 + TypeScript + Vite** 构建的社交媒体类应用，模仿 Threads 的核心功能。项目采用现代化前端技术栈，支持用户认证、发帖互动、时间线浏览等完整社交功能。

---

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | ^3.5.30 | 前端框架 |
| TypeScript | ~5.9.3 | 类型安全 |
| Vite | ^8.0.1 | 构建工具 |
| Pinia | ^3.0.4 | 状态管理 |
| Vue Router | ^4.6.4 | 路由管理 |
| Element Plus | ^2.13.6 | UI组件库 |

---

## 功能模块详解

### 1. 用户认证（1天）

#### 功能需求
- 邮箱注册/登录
- 第三方登录（Google 或模拟 Instagram）
- 简单 Profile（头像、用户名、bio）

#### 实现方式

**认证流程设计**
```typescript
// stores/auth.ts (新增)
export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const isLoggedIn = computed(() => !!user.value)
  
  // 邮箱登录
  async function login(email: string, password: string) {
    const response = await api.login(email, password)
    user.value = response.data
    localStorage.setItem('token', response.token)
  }
  
  // Google OAuth登录
  async function loginWithGoogle() {
    // 调用Google OAuth API
    const credential = await googleAuth.signIn()
    const response = await api.loginWithGoogle(credential)
    user.value = response.data
  }
  
  // 注册
  async function register(userData: RegisterData) {
    await api.register(userData)
  }
  
  // 登出
  function logout() {
    user.value = null
    localStorage.removeItem('token')
  }
  
  return { user, isLoggedIn, login, loginWithGoogle, register, logout }
})
```

**Profile 数据结构**
```typescript
interface User {
  id: string
  username: string
  email: string
  avatar: string
  bio: string
  followers: number
  following: number
  createdAt: Date
}
```

**UI 组件**
- `LoginPage.vue` - 登录表单（邮箱 + 密码 + 第三方按钮）
- `RegisterPage.vue` - 注册表单
- `ProfileEdit.vue` - 编辑个人资料

---

### 2. 发帖功能（1-2天）

#### 功能需求
- 文本帖（支持简单 Markdown 或换行）
- 可选上传图片（1-多张）
- 支持基本线程（回复形成对话链）

#### 实现方式

**帖子数据结构**
```typescript
interface Post {
  id: string
  userId: string
  username: string
  avatar: string
  content: string
  images?: string[]
  createdAt: Date
  likes: number
  isLiked: boolean
  comments: Comment[]
  shares: number
  repostCount: number
  replyTo?: string  // 回复的帖子ID
  threadRoot?: string  // 线程根帖子ID
}
```

**图片上传方案**
```typescript
// 使用 Cloudinary
async function uploadImages(files: File[]): Promise<string[]> {
  const urls: string[] = []
  for (const file of files) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('upload_preset', 'threads_clone')
    
    const response = await fetch(
      'https://api.cloudinary.com/v1_1/your-cloud-name/image/upload',
      { method: 'POST', body: formData }
    )
    const data = await response.json()
    urls.push(data.secure_url)
  }
  return urls
}
```

**线程回复实现**
```typescript
// stores/post.ts
function replyToPost(postId: string, content: string) {
  const parentPost = postsById.value.get(postId)
  if (parentPost) {
    const newPost: Post = {
      ...basePost,
      content,
      replyTo: postId,
      threadRoot: parentPost.threadRoot || postId
    }
    posts.value.unshift(newPost)
  }
}
```

**UI 组件**
- `PublishPage.vue` - 发帖表单，支持图片拖拽上传
- `ThreadView.vue` - 线程对话链展示

---

### 3. Feed 时间线（1-2天）

#### 功能需求
- Following Feed（关注的人的帖，按时间排序）
- 可选简单 For You（基于点赞/随机）

#### 实现方式

**Feed 类型**
```typescript
// stores/feed.ts (新增)
export const useFeedStore = defineStore('feed', () => {
  const activeFeed = ref<'following' | 'for-you'>('following')
  const followingPosts = ref<Post[]>([])
  const forYouPosts = ref<Post[]>([])
  
  // 获取关注列表的帖子
  async function fetchFollowingFeed() {
    const followedUserIds = currentUser.value?.followingIds || []
    followingPosts.value = posts.value
      .filter(p => followedUserIds.includes(p.userId))
      .sort((a, b) => b.createdAt.getTime() - a.createdAt.getTime())
  }
  
  // For You 推荐
  async function fetchForYouFeed() {
    // 基于点赞数排序或随机推荐
    forYouPosts.value = [...posts.value]
      .filter(p => p.likes > 10)  // 筛选热门帖子
      .sort(() => Math.random() - 0.5)  // 随机打乱
      .slice(0, 20)
  }
  
  return { activeFeed, followingPosts, forYouPosts, fetchFollowingFeed, fetchForYouFeed }
})
```

**无限滚动**
```typescript
// 使用 Intersection Observer 实现无限滚动
const observer = new IntersectionObserver(
  (entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        loadMorePosts()
      }
    })
  },
  { rootMargin: '200px' }
)
```

**UI 组件**
- `FeedSwitch.vue` - Following / For You 切换
- `FeedList.vue` - 帖子列表（支持无限滚动）

---

### 4. 核心互动（1天）

#### 功能需求
- 点赞、回复/评论、转发（repost）
- 显示回复数/点赞数

#### 实现方式

**点赞功能**
```typescript
// stores/post.ts
function toggleLike(postId: string) {
  const post = postsById.value.get(postId)
  if (post) {
    post.isLiked = !post.isLiked
    post.likes += post.isLiked ? 1 : -1
  }
}
```

**转发功能**
```typescript
function repost(postId: string) {
  const originalPost = postsById.value.get(postId)
  if (originalPost) {
    // 创建转发帖子
    const repost: Post = {
      ...originalPost,
      id: Date.now().toString(),
      content: `RT @${originalPost.username}: ${originalPost.content}`,
      createdAt: new Date(),
      likes: 0,
      isLiked: false,
      comments: [],
      shares: 0,
      repostCount: 0
    }
    posts.value.unshift(repost)
    originalPost.repostCount++
  }
}
```

**评论功能**
```typescript
function addComment(postId: string, content: string) {
  const post = postsById.value.get(postId)
  if (post) {
    const comment: Comment = {
      id: Date.now().toString(),
      postId,
      userId: currentUser.value!.id,
      username: currentUser.value!.username,
      avatar: currentUser.value!.avatar,
      content,
      createdAt: new Date(),
      likes: 0,
      isLiked: false
    }
    post.comments.push(comment)
  }
}
```

**UI 组件**
- `Post.vue` - 帖子卡片，包含所有互动按钮
- `CommentSection.vue` - 评论区组件

---

### 5. 个人页面与基本发现（1天）

#### 功能需求
- 自己的 Profile + 发帖列表
- 搜索用户/简单全局 Feed
- 关注/取消关注

#### 实现方式

**用户搜索**
```typescript
// stores/user.ts (新增)
export const useUserStore = defineStore('users', () => {
  const users = ref<User[]>([])
  const searchQuery = ref('')
  
  const searchResults = computed(() => {
    if (!searchQuery.value) return []
    return users.value.filter(u => 
      u.username.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  })
  
  async function follow(userId: string) {
    const user = users.value.find(u => u.id === userId)
    if (user) {
      user.followers++
      currentUser.value?.followingIds.push(userId)
    }
  }
  
  async function unfollow(userId: string) {
    const user = users.value.find(u => u.id === userId)
    if (user) {
      user.followers--
      const index = currentUser.value?.followingIds.indexOf(userId)
      if (index !== undefined && index > -1) {
        currentUser.value.followingIds.splice(index, 1)
      }
    }
  }
  
  return { users, searchQuery, searchResults, follow, unfollow }
})
```

**个人页面数据**
```typescript
// PersonPage.vue
const userPosts = computed(() => {
  return postStore.getUserPosts(userId)
})
```

**UI 组件**
- `PersonPage.vue` - 用户个人主页
- `SearchPage.vue` - 搜索页面（用户 + 帖子）
- `FollowButton.vue` - 关注/取消关注按钮

---

### 6. 通知（半天-1天）

#### 功能需求
- 简单的点赞/回复通知
- 实时用 WebSocket 或轮询

#### 实现方式

**通知数据结构**
```typescript
interface Notification {
  id: string
  type: 'like' | 'comment' | 'follow' | 'reply'
  userId: string
  username: string
  avatar: string
  postId?: string
  content?: string
  createdAt: Date
  isRead: boolean
}
```

**轮询实现**
```typescript
// stores/notification.ts (新增)
export const useNotificationStore = defineStore('notifications', () => {
  const notifications = ref<Notification[]>([])
  const unreadCount = computed(() => 
    notifications.value.filter(n => !n.isRead).length
  )
  
  let pollInterval: number | null = null
  
  function startPolling() {
    pollInterval = window.setInterval(async () => {
      const newNotifications = await api.getNotifications()
      notifications.value = [...newNotifications, ...notifications.value]
    }, 10000)  // 每10秒轮询
  }
  
  function stopPolling() {
    if (pollInterval) {
      clearInterval(pollInterval)
      pollInterval = null
    }
  }
  
  function markAsRead(notificationId: string) {
    const notification = notifications.value.find(n => n.id === notificationId)
    if (notification) {
      notification.isRead = true
    }
  }
  
  function markAllAsRead() {
    notifications.value.forEach(n => n.isRead = true)
  }
  
  return { notifications, unreadCount, startPolling, stopPolling, markAsRead, markAllAsRead }
})
```

**WebSocket 实现（可选）**
```typescript
// 实时通知 WebSocket
const ws = new WebSocket('wss://api.threads-clone.com/notifications')
ws.onmessage = (event) => {
  const notification = JSON.parse(event.data)
  notificationStore.notifications.unshift(notification)
}
```

**UI 组件**
- `NotificationPanel.vue` - 通知面板
- `NotificationItem.vue` - 单个通知项

---

### 7. 响应式网页 UI（贯穿）

#### 功能需求
- 干净的单列布局（类似 Threads）
- 移动端友好
- 暗黑模式可选

#### 实现方式

**布局架构**
```typescript
// Layout.vue - 单列布局
<div class="app-layout">
  <SideNav v-if="!isMobile" />
  <main class="main-content">
    <router-view />
  </main>
</div>
```

**响应式断点**
```css
/* 移动端适配 */
@media (max-width: 768px) {
  .app-layout {
    flex-direction: column;
  }
  
  .main-content {
    width: 100%;
    max-width: 100%;
  }
}
```

**暗黑模式**
```typescript
// stores/theme.ts (新增)
export const useThemeStore = defineStore('theme', () => {
  const isDark = ref(true)  // 默认暗黑模式
  
  function toggleTheme() {
    isDark.value = !isDark.value
    localStorage.setItem('theme', isDark.value ? 'dark' : 'light')
    updateDOMTheme()
  }
  
  function updateDOMTheme() {
    document.documentElement.className = isDark.value ? 'dark' : 'light'
  }
  
  return { isDark, toggleTheme }
})
```

**CSS 变量**
```css
:root {
  --bg-primary: #ffffff;
  --text-primary: #1a1a1a;
}

.dark {
  --bg-primary: #000000;
  --text-primary: #ffffff;
}
```

---

## 项目结构

```
src/
├── api/              # API接口
│   ├── auth.ts       # 认证相关API
│   ├── posts.ts      # 帖子相关API
│   ├── users.ts      # 用户相关API
│   └── notifications.ts # 通知API
├── components/       # 公共组件
│   ├── Post.vue      # 帖子卡片
│   ├── CommentSection.vue # 评论区
│   ├── FollowButton.vue # 关注按钮
│   └── NotificationItem.vue # 通知项
├── data/             # Mock数据
├── layout/           # 布局组件
│   ├── Layout.vue    # 主布局
│   └── components/
│       └── SideNav.vue # 侧边导航
├── pages/            # 页面组件
│   ├── LoginPage.vue
│   ├── RegisterPage.vue
│   ├── Recommond.vue
│   ├── Following.vue
│   ├── LikePage.vue
│   ├── SearchPage.vue
│   ├── PersonPage.vue
│   ├── PublishPage.vue
│   └── NotificationPage.vue
├── router/           # 路由配置
├── stores/           # Pinia状态管理
│   ├── auth.ts       # 认证状态
│   ├── post.ts       # 帖子状态
│   ├── feed.ts       # Feed状态
│   ├── user.ts       # 用户状态
│   ├── notification.ts # 通知状态
│   └── theme.ts      # 主题状态
├── types/            # TypeScript类型定义
├── utils/            # 工具函数
├── App.vue           # 根组件
├── main.ts           # 入口文件
└── style.css         # 全局样式（含暗黑模式）
```

---

## 核心实现细节

### 状态管理架构

```
┌─────────────────────────────────────────────────────────────┐
│                      Pinia Stores                           │
├─────────────┬─────────────┬─────────────┬───────────────────┤
│   auth.ts   │  post.ts    │  feed.ts    │  user.ts          │
│ ┌─────────┐ │ ┌─────────┐ │ ┌─────────┐ │ ┌─────────────┐   │
│ │ user    │ │ │ posts   │ │ │ following│ │ │ users      │   │
│ │ isLogin │ │ │ likes   │ │ │ forYou   │ │ │ followingIds│   │
│ └─────────┘ │ │ comments│ │ └─────────┘ │ └─────────────┘   │
│             │ └─────────┘ │             │                   │
├─────────────┼─────────────┼─────────────┼───────────────────┤
│ notification.ts │ theme.ts │                               │
│ ┌─────────────┐ │ ┌─────┐ │                               │
│ │ items      │ │ │ dark │ │                               │
│ │ unreadCount│ │ └─────┘ │                               │
│ └─────────────┘ │                                         │
└─────────────────┴───────────────────────────────────────────┘
```

### 数据流设计

1. **认证数据流**：Login → AuthStore → LocalStorage → 全局用户状态
2. **帖子数据流**：Publish → PostStore → FeedStore → FeedList
3. **互动数据流**：Like/Comment → PostStore → 实时更新UI
4. **通知数据流**：WebSocket/Polling → NotificationStore → NotificationPanel

---

## 运行项目

```bash
# 安装依赖
npm install

# 开发模式
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

---

## 功能优先级与时间预估

| 功能模块 | 预估时间 | 优先级 |
|----------|----------|--------|
| 用户认证 | 1天 | 高 |
| 发帖功能 | 1-2天 | 高 |
| Feed时间线 | 1-2天 | 高 |
| 核心互动 | 1天 | 高 |
| 个人页面与发现 | 1天 | 中 |
| 通知系统 | 0.5-1天 | 中 |
| 响应式UI/暗黑模式 | 贯穿 | 中 |

---

## 总结

该项目是一个功能完整的社交媒体前端应用，具有以下特点：

1. **模块化设计**：组件职责清晰，易于维护和扩展
2. **响应式布局**：单列设计，移动端友好
3. **状态管理**：Pinia提供高效的全局状态管理
4. **类型安全**：TypeScript确保代码质量
5. **实时通知**：支持轮询和WebSocket两种方案
6. **暗黑模式**：完整的主题切换支持

项目结构清晰，代码规范，是学习Vue 3现代化开发的良好示例。