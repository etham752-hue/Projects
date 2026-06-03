/**
 * 用户相关 API
 */
import apiClient from './client'
import type { UserResponse } from '@/types/post'

/**
 * 获取当前登录用户信息
 */
export async function getCurrentUser(): Promise<UserResponse> {
  const res = await apiClient.get<any, { success: boolean; data: UserResponse }>('/users/me')
  return res.data
}

/**
 * 获取用户个人主页
 */
export async function getUserProfile(userId: string): Promise<UserResponse> {
  const res = await apiClient.get<any, { success: boolean; data: UserResponse }>(
    `/users/${userId}`
  )
  return res.data
}

/**
 * 搜索用户
 */
export async function searchUsers(query: string): Promise<UserResponse[]> {
  const res = await apiClient.get<any, { success: boolean; data: UserResponse[] }>(
    `/users/search?q=${encodeURIComponent(query)}`
  )
  return res.data || []
}

/**
 * 关注用户
 */
export async function followUser(userId: string): Promise<void> {
  await apiClient.post(`/users/${userId}/follow`)
}

/**
 * 取消关注用户
 */
export async function unfollowUser(userId: string): Promise<void> {
  await apiClient.post(`/users/${userId}/unfollow`)
}

/**
 * 获取用户关注列表
 */
export async function getUserFollowings(userId: string): Promise<UserResponse[]> {
  const res = await apiClient.get<any, { success: boolean; data: UserResponse[] }>(
    `/users/${userId}/following`
  )
  return res.data || []
}
