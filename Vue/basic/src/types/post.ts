/**
 * 类型定义 — 与后端 DTO 对应
 */

/** 用户信息（后端返回格式） */
export interface UserResponse {
  id: string
  username: string
  email: string
  avatar: string
  bio: string
  followersCount: number
  followingCount: number
  following: boolean  // 当前用户是否关注了此用户
}

/** 帖子响应（后端返回格式） */
export interface PostResponse {
  id: string
  content: string
  images: string[]
  createdAt: string       // ISO 日期字符串
  likeCount: number
  commentCount: number
  repostCount: number
  liked: boolean
  reposted: boolean
  replyTo: string | null
  threadRoot: string | null
  repostOf: string | null
  repostedFrom: RepostedFrom | null
  user: PostUser
}

export interface PostUser {
  id: string
  username: string
  avatar: string
}

export interface RepostedFrom {
  userId: string
  username: string
  avatar: string
}

/** 评论 */
export interface CommentResponse {
  id: string
  content: string
  createdAt: string
  likeCount: number
  user: PostUser
}

/** 前端使用的帖子类型（兼容旧代码 + 新 API） */
export interface Post {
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
  isReposted: boolean
  replyTo?: string
  threadRoot?: string
  repostOf?: string
  repostedFrom?: RepostedFrom
}

/** 前端使用的评论类型 */
export interface Comment {
  id: string
  postId: string
  userId: string
  username: string
  avatar: string
  content: string
  createdAt: Date
  likes: number
  isLiked: boolean
}

/** 用户类型（前端 Store 使用） */
export interface User {
  id: string
  username: string
  email?: string
  avatar: string
  bio?: string
  followers: number
  following: number
  followingIds?: string[]
  isFollowing?: boolean
}

/**
 * 将后端 PostResponse 转为前端 Post 格式
 */
export function toPost(p: PostResponse): Post {
  return {
    id: p.id,
    userId: p.user.id,
    username: p.user.username,
    avatar: p.user.avatar,
    content: p.content,
    images: p.images?.length > 0 ? p.images : undefined,
    createdAt: new Date(p.createdAt),
    likes: p.likeCount,
    isLiked: p.liked,
    comments: [],
    shares: 0,
    repostCount: p.repostCount,
    isReposted: p.reposted,
    replyTo: p.replyTo || undefined,
    threadRoot: p.threadRoot || undefined,
    repostOf: p.repostOf || undefined,
    repostedFrom: p.repostedFrom ? {
      userId: p.repostedFrom.userId,
      username: p.repostedFrom.username,
      avatar: p.repostedFrom.avatar
    } : undefined
  }
}
