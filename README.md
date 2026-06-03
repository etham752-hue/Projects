# 觅趣 (MiQu) — 简易社交系统

**学生课程作业项目** · Java Spring Boot + Vue 3 全栈开发

一个风格仿照 **Threads 网页版** 的轻量级社交平台，支持发帖、回复链（线程）、点赞、转发、关注、搜索和实时通知。

---

## 项目截图预览

> 界面风格：简约黑白灰 · 左侧导航 + 中间信息流 + 右侧卡片

```
┌──────────┬──────────────────────┬─────────────┐
│  觅趣    │      已关注           │   搜索用户   │
│  ──────  │                      │  ──────────  │
│  🏠 首页  │  ┌────────────────┐  │  推荐关注    │
│  🔍 搜索  │  │ 用户头像 用户名  │  │  · 用户1    │
│  ✏️ 发帖  │  │ 帖子内容...    │  │  · 用户2    │
│  🔔 通知  │  │ ❤️ 💬 🔄     │  │  ──────────  │
│  👤 个人  │  └────────────────┘  │  热门话题    │
│  ──────  │  ┌────────────────┐  │  #Vue3       │
│  ☀️ 主题  │  │ 另一条帖子...   │  │  #前端开发   │
│  🚪 退出  │  └────────────────┘  │  #生活记录   │
└──────────┴──────────────────────┴─────────────┘
```

---

## 技术栈

### 后端 (Backend)
| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17+ (当前使用 25) | 编程语言 |
| Spring Boot | 3.4.5 | 后端框架 |
| Spring Security | 6.x | 认证与授权 |
| Spring Data JPA | 3.x | ORM 数据访问 |
| JWT (jjwt) | 0.12.5 | Token 认证 |
| MySQL | 9.x | 关系型数据库 |
| WebSocket | - | 实时通知推送（可选） |
| Maven | 3.x | 项目构建 |

### 前端 (Frontend)
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5.x | 前端框架 |
| TypeScript | 5.9.x | 类型安全 |
| Vite | 8.x | 构建工具 |
| Pinia | 3.x | 状态管理 |
| Vue Router | 4.x | 路由管理 |
| Axios | 1.7.x | HTTP 请求 |

---

## 功能列表

### 核心功能
- ✅ **用户认证** — 注册、登录、JWT Token 认证（BCrypt 加密密码）
- ✅ **发帖** — 文本帖（支持换行、#标签、链接）+ 可选上传图片（最多4张）
- ✅ **信息流** — 已关注（关注用户的时间线，按时间排序）
- ✅ **帖子互动** — 点赞/取消点赞、评论、转发（Repost）
- ✅ **回复链（线程）** — 帖子和回复形成对话链，支持嵌套查看
- ✅ **用户搜索** — 搜索用户（用户名/简介）和帖子内容（模糊匹配 + 防抖）
- ✅ **关注系统** — 关注/取消关注用户
- ✅ **个人主页** — 查看个人资料、帖子列表、粉丝/关注数
- ✅ **通知系统** — 点赞/评论/关注/转发通知（10秒轮询）
- ✅ **暗黑模式** — 深色/浅色主题切换，默认跟随系统设置
- ✅ **热门话题** — 右侧栏话题标签，点击跳转搜索
- ✅ **桌面端布局** — 左侧导航 + 中间信息流 + 右侧面板，三栏布局

---

## 项目结构

```
D:/Threads/
│
├── backend/                          # Java Spring Boot 后端
│   ├── pom.xml                       # Maven 依赖配置
│   ├── src/main/java/com/threads/
│   │   ├── ThreadsApplication.java   # 启动类
│   │   ├── config/
│   │   │   ├── SecurityConfig.java   # Spring Security 安全配置
│   │   │   ├── WebSocketConfig.java  # WebSocket 实时推送配置
│   │   │   ├── WebConfig.java        # 静态资源配置（图片访问）
│   │   │   ├── DataInitializer.java  # 测试数据初始化
│   │   │   └── GlobalExceptionHandler.java  # 全局异常处理
│   │   ├── controller/               # REST 控制器层
│   │   │   ├── AuthController.java   # 登录/注册接口
│   │   │   ├── PostController.java   # 帖子/点赞/评论/转发接口
│   │   │   ├── UserController.java   # 用户搜索/关注接口
│   │   │   └── NotificationController.java  # 通知接口
│   │   ├── dto/                      # 数据传输对象（请求/响应）
│   │   │   ├── LoginRequest.java
│   │   │   ├── RegisterRequest.java
│   │   │   ├── PostRequest.java
│   │   │   ├── PostResponse.java
│   │   │   ├── UserResponse.java
│   │   │   ├── CommentResponse.java
│   │   │   ├── NotificationResponse.java
│   │   │   └── ApiResponse.java      # 统一响应格式
│   │   ├── model/                    # JPA 实体类
│   │   │   ├── User.java             # 用户实体
│   │   │   ├── Post.java             # 帖子实体（含线程/转发字段）
│   │   │   ├── Comment.java          # 评论实体
│   │   │   ├── Like.java             # 点赞实体
│   │   │   └── Notification.java     # 通知实体
│   │   ├── repository/               # 数据访问层（Spring Data JPA）
│   │   │   ├── UserRepository.java
│   │   │   ├── PostRepository.java
│   │   │   ├── CommentRepository.java
│   │   │   ├── LikeRepository.java
│   │   │   └── NotificationRepository.java
│   │   ├── service/                  # 业务逻辑层
│   │   │   ├── AuthService.java      # 认证服务
│   │   │   ├── PostService.java      # 帖子服务（核心业务）
│   │   │   ├── UserService.java      # 用户服务
│   │   │   └── NotificationService.java  # 通知服务
│   │   └── security/                 # JWT 安全组件
│   │       ├── JwtTokenProvider.java       # Token 生成/解析
│   │       └── JwtAuthenticationFilter.java # 认证过滤器
│   └── src/main/resources/
│       └── application.yml           # 应用配置
│
├── Vue/basic/                        # Vue 3 前端
│   ├── package.json                  # npm 依赖
│   ├── vite.config.ts                # Vite 配置
│   ├── index.html                    # 入口 HTML
│   └── src/
│       ├── main.ts                   # 应用入口
│       ├── App.vue                   # 根组件
│       ├── style.css                 # 全局样式 + CSS 变量（主题）
│       ├── api/                      # API 请求层
│       │   ├── client.ts             # Axios 实例 + 拦截器
│       │   ├── auth.ts               # 认证 API
│       │   ├── posts.ts              # 帖子 API
│       │   ├── users.ts              # 用户 API
│       │   └── notifications.ts      # 通知 API
│       ├── types/
│       │   └── post.ts               # TypeScript 类型定义
│       ├── router/
│       │   └── index.ts              # 路由配置 + 守卫
│       ├── stores/                   # Pinia 状态管理
│       │   ├── auth.ts               # 认证状态
│       │   ├── feed.ts               # Feed 信息流状态
│       │   ├── post.ts               # 帖子状态
│       │   ├── user.ts               # 用户状态
│       │   ├── theme.ts              # 主题状态
│       │   └── notification.ts       # 通知状态
│       ├── layout/
│       │   ├── Layout.vue            # 主布局（桌面三栏）
│       │   └── components/
│       │       └── SideNav.vue       # 左侧导航栏
│       ├── components/
│       │   ├── Post.vue              # 帖子卡片组件
│       │   ├── RightSidebar.vue      # 右侧面板（搜索+推荐+话题）
│       │   └── NotificationPanel.vue # 通知浮层
│       └── pages/                    # 页面组件
│           ├── HomePage.vue          # 首页信息流（已关注）
│           ├── LoginPage.vue         # 登录页
│           ├── RegisterPage.vue      # 注册页
│           ├── SearchPage.vue        # 搜索页
│           ├── PublishPage.vue       # 发帖页
│           ├── PersonPage.vue        # 个人主页
│           └── PostDetail.vue        # 帖子详情+线程
│
├── README.md                         # 项目文档（本文件）
└── 功能实现说明文档.md               # 详细功能实现文档
```

---

## 快速开始

### 环境要求

- **JDK 17** 或更高版本
- **Node.js 18** 或更高版本
- **MySQL 8.0** 或更高版本
- **Maven 3.8** 或更高版本（或用 IDE 自带的 Maven）

### 1. 创建数据库

首先登录 MySQL 创建数据库：

```sql
CREATE DATABASE miqu_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置数据库连接

编辑 `backend/src/main/resources/application.yml`，修改数据库用户名和密码：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/miqu_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
    username: root      # 改成你的 MySQL 用户名
    password: root      # 改成你的 MySQL 密码
```

### 3. 启动后端

```bash
# 进入后端目录
cd backend

# 使用 Maven 启动 Spring Boot（首次运行会自动下载依赖）
mvn spring-boot:run

# 或者用 IDE（IntelliJ IDEA / Eclipse）直接运行 ThreadsApplication.java
```

后端启动后：
- API 地址：`http://localhost:8088/api`
- 数据库会自动建表并插入演示数据

### 4. 启动前端

```bash
# 进入前端目录
cd Vue/basic

# 安装依赖（首次运行）
npm install

# 启动开发服务器
npm run dev
```

前端启动后访问：`http://localhost:5173`

### 5. 登录演示账号

应用首次启动时会自动插入 6 个演示用户和 7 条示例帖子。

| 邮箱 | 密码 | 角色 |
|------|------|------|
| `user@example.com` | `password` | 普通用户 |
| `tech@example.com` | `password` | 技术达人 |

---

## API 接口文档

### 基础说明
- 基础路径：`http://localhost:8088/api`
- 认证方式：请求头 `Authorization: Bearer <token>`
- 响应格式：`{ success: boolean, message: string, data: any }`

### 认证接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/auth/register` | 用户注册 | 否 |
| POST | `/auth/login` | 用户登录 | 否 |

**注册请求体：**
```json
{
  "username": "新用户",
  "email": "new@example.com",
  "password": "123456",
  "bio": "个人简介（可选）"
}
```

**登录/注册成功后返回：**
```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "user": {
      "id": "uuid",
      "username": "我的账号",
      "email": "user@example.com",
      "avatar": "https://api.dicebear.com/7.x/avataaars/svg?seed=...",
      "bio": "个人简介",
      "followersCount": 0,
      "followingCount": 0,
      "following": false
    }
  }
}
```

### 帖子接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/posts` | 发布帖子（multipart/form-data） | 是 |
| GET | `/posts/{id}` | 获取帖子详情（含回复线程） | 是 |
| POST | `/posts/{id}/like` | 点赞/取消点赞（切换式） | 是 |
| POST | `/posts/{id}/comments` | 添加评论 | 是 |
| GET | `/posts/{id}/comments` | 获取评论列表 | 是 |
| POST | `/posts/{id}/repost` | 转发帖子 | 是 |
| GET | `/posts/feed/following` | 关注Feed（已关注用户的帖子） | 是 |
| GET | `/posts/feed/for-you` | 推荐Feed（按热度排序） | 是 |
| GET | `/posts/search?q=关键词` | 搜索帖子 | 是 |
| GET | `/posts/user/{userId}` | 获取用户帖子列表 | 是 |

**发布帖子请求：** 使用 `multipart/form-data`
- `content`：JSON 字符串 `{"content":"帖子内容","replyTo":null,"repostOf":null}`
- `images`：图片文件（可选，最多4张）

### 用户接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/users/me` | 获取当前登录用户信息 | 是 |
| GET | `/users/{id}` | 查看用户主页 | 是 |
| GET | `/users/search?q=关键词` | 搜索用户（用户名/简介模糊匹配） | 是 |
| POST | `/users/{id}/follow` | 关注用户 | 是 |
| POST | `/users/{id}/unfollow` | 取消关注 | 是 |
| GET | `/users/{id}/following` | 获取用户关注列表 | 是 |

### 通知接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/notifications` | 获取通知列表 | 是 |
| GET | `/notifications/unread-count` | 获取未读通知数量 | 是 |
| PUT | `/notifications/{id}/read` | 标记单条已读 | 是 |
| PUT | `/notifications/read-all` | 全部标记已读 | 是 |

---

## 数据库设计

```
┌─────────────────────┐
│       users         │
├─────────────────────┤
│ id (PK, UUID)       │
│ username (UNIQUE)   │
│ email (UNIQUE)      │
│ password (BCrypt)   │
│ avatar              │
│ bio                 │
│ followers_count     │
│ following_count     │
│ created_at          │
└──────┬──────────────┘
       │
       │  follows (多对多关联表)
       │  ┌──────────────┐
       │  │ followed_id  │──┐
       │  │ follower_id  │──┤ (都指向 users.id)
       │  └──────────────┘  │
       │                    │
┌──────┴──────────────┐     │
│       posts         │     │
├─────────────────────┤     │
│ id (PK, UUID)       │     │
│ user_id (FK)        │─────┤
│ content             │     │
│ images (逗号分隔)    │     │
│ like_count          │     │
│ comment_count       │     │
│ repost_count        │     │
│ reply_to            │     │
│ thread_root         │     │
│ repost_of           │     │
│ created_at          │     │
└─────────┬───────────┘     │
          │                 │
┌─────────┴───────────┐     │
│      comments       │     │
├─────────────────────┤     │
│ id (PK)             │     │
│ post_id (FK)        │─────┤
│ user_id (FK)        │─────┘
│ content             │
│ like_count          │
│ created_at          │
└─────────────────────┘

┌─────────────────────┐
│       likes         │
├─────────────────────┤
│ id (PK)             │
│ post_id (FK)        │
│ user_id (FK)        │  (UNIQUE: user_id + post_id)
│ created_at          │
└─────────────────────┘

┌─────────────────────┐
│   notifications     │
├─────────────────────┤
│ id (PK)             │
│ type                │  like/comment/follow/reply/repost
│ recipient_id (FK)   │
│ sender_id (FK)      │
│ post_id             │  (可为空)
│ content             │  (可为空)
│ is_read             │
│ created_at          │
└─────────────────────┘
```

---

## 核心设计说明

### 为什么有些字段是冗余的？

`like_count`、`comment_count`、`followers_count` 等计数字段直接存在主表而不是每次都 `SELECT COUNT(*)`：

1. **性能** — 避免每次展示帖子列表都做聚合查询
2. **简单** — 学生作业级别，不需要复杂的缓存层
3. **实际生产中也常用** — Twitter、Instagram 等都会冗余存储计数

### JWT 认证流程

```
用户登录 → 服务器验证邮箱密码 → 生成 JWT Token → 返回给前端
前端存储 Token 到 localStorage → 每次请求带 Authorization: Bearer <token>
服务器 JwtAuthenticationFilter 拦截请求 → 验证 Token → 放行/拒绝
```

### 回复链（线程）设计

帖子和回复共用同一张 `posts` 表，通过两个字段区分：
- `replyTo`：直接回复了哪条帖子
- `threadRoot`：整个对话链的根帖子 ID

查询整个对话链时：`SELECT * FROM posts WHERE thread_root = 'xxx' ORDER BY created_at ASC`

### 通知系统

- 前端每 **10 秒**轮询一次 `/api/notifications/unread-count`
- 点赞、评论、转发、关注操作会触发后端创建通知
- 支持 WebSocket 实时推送（可选，当前以降级轮询方式运行）

### 图片存储

图片存储在服务器本地 `uploads/` 目录，数据库中只保存访问路径（如 `/uploads/a1b2c3d4.jpg`）。多个图片路径用逗号拼接存入 `images` 字段。

---

## FAQ

**Q: 如何重置数据库？**
A: 删除并重建数据库即可：
```sql
DROP DATABASE miqu_db;
CREATE DATABASE miqu_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
重启后端会自动建表并插入种子数据。

**Q: 前端连接不上后端？**
A: 检查以下三点：
1. 后端是否启动在 8088 端口
2. 浏览器控制台是否有 CORS 错误（后端已配置允许 localhost:5173 跨域）
3. `src/api/client.ts` 中 baseURL 是否正确

**Q: 图片上传到哪里？**
A: 图片存储在 `backend/uploads/` 目录。生产环境建议使用 Cloudinary 或 Supabase Storage，只需修改 `PostService.java` 中的 `saveImages` 方法。

**Q: 如何添加新功能？**
A: 
1. 后端：新建 Entity → Repository → Service → Controller
2. 前端：新建 API 模块 → Store → 页面组件
3. 保持 Controller → Service → Repository 分层清晰

---

## 补充文档

- `功能实现说明文档.md`：每个功能的详细实现说明（面向零基础，含源码解析）
- `backend/src/main/resources/application.yml`：后端配置（端口、数据库、JWT）
- `Vue/basic/vite.config.ts`：前端构建配置

---

## 许可

本项目仅用于学习用途，不作为商业使用。

---

*最后更新：2026年5月*
