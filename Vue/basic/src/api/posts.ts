/**
 * 帖子相关 API
 */
import apiClient from './client'
import type { PostResponse } from '@/types/post'

/**
 * 获取关注 Feed
 */
export async function getFollowingFeed(page = 0, size = 20): Promise<PostResponse[]> {
  const res = await apiClient.get<any, { success: boolean; data: PostResponse[] }>(
    `/posts/feed/following?page=${page}&size=${size}`
  )
  return res.data || []
}

/**
 * 获取推荐 Feed
 */
export async function getForYouFeed(page = 0, size = 20): Promise<PostResponse[]> {
  const res = await apiClient.get<any, { success: boolean; data: PostResponse[] }>(
    `/posts/feed/for-you?page=${page}&size=${size}`
  )
  return res.data || []
}

/**
 * 发布帖子
 */
export async function createPost(
  content: string, images?: File[], replyTo?: string, repostOf?: string
): Promise<PostResponse> {
  const formData = new FormData()
  formData.append('content', new Blob([JSON.stringify({
    content,
    replyTo: replyTo || null,
    repostOf: repostOf || null
  })], { type: 'application/json' }))

  if (images && images.length > 0) {
    images.forEach(img => formData.append('images', img))
  }

  const res = await apiClient.post<any, { success: boolean; data: PostResponse }>(
    '/posts', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    }
  )
  return res.data
}

/**
 * 点赞/取消点赞帖子
 */
export async function toggleLike(postId: string): Promise<void> {
  await apiClient.post(`/posts/${postId}/like`)
}

/**
 * 转发帖子
 */
export async function repostPost(postId: string): Promise<PostResponse> {
  const res = await apiClient.post<any, { success: boolean; data: PostResponse }>(
    `/posts/${postId}/repost`
  )
  return res.data
}

/**
 * 获取帖子详情（含回复链）
 */
export async function getPostDetail(postId: string): Promise<{
  post: PostResponse
  replies: PostResponse[]
}> {
  const res = await apiClient.get<any, { success: boolean; data: any }>(
    `/posts/${postId}`
  )
  return res.data
}

/**
 * 添加评论
 */
export async function addComment(postId: string, content: string): Promise<void> {
  await apiClient.post(`/posts/${postId}/comments`, { content })
}

/**
 * 获取帖子评论
 */
export async function getComments(postId: string): Promise<any[]> {
  const res = await apiClient.get<any, { success: boolean; data: any[] }>(
    `/posts/${postId}/comments`
  )
  return res.data || []
}

/**
 * 搜索帖子
 */
export async function searchPosts(query: string): Promise<PostResponse[]> {
  const res = await apiClient.get<any, { success: boolean; data: PostResponse[] }>(
    `/posts/search?q=${encodeURIComponent(query)}`
  )
  return res.data || []
}

/**
 * 获取用户帖子列表
 */
export async function getUserPosts(userId: string): Promise<PostResponse[]> {
  const res = await apiClient.get<any, { success: boolean; data: PostResponse[] }>(
    `/posts/user/${userId}`
  )
  return res.data || []
}
