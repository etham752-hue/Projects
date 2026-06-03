/**
 * 用户 Store — 管理用户列表、搜索、关注
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/types/post'
import * as userApi from '@/api/users'
import { useAuthStore } from './auth'

export const useUserStore = defineStore('users', () => {
  const users = ref<User[]>([])
  const searchQuery = ref('')
  const isLoading = ref(false)

  const authStore = useAuthStore()

  /** 搜索结果 */
  const searchResults = computed(() => {
    if (!searchQuery.value.trim()) return []
    const q = searchQuery.value.toLowerCase()
    return users.value.filter(u =>
      u.username.toLowerCase().includes(q) ||
      u.bio?.toLowerCase().includes(q)
    )
  })

  /**
   * 搜索用户（远程）
   */
  async function searchUsersRemote(query: string): Promise<User[]> {
    if (!query.trim()) return []
    isLoading.value = true
    try {
      const data = await userApi.searchUsers(query)
      const list = data.map(u => ({
        id: u.id,
        username: u.username,
        avatar: u.avatar,
        bio: u.bio,
        followers: u.followersCount,
        following: u.followingCount,
        isFollowing: u.following
      }))
      // 缓存到本地列表
      mergeUsers(list)
      return list
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取用户资料
   */
  async function fetchUserProfile(userId: string): Promise<User | null> {
    try {
      const u = await userApi.getUserProfile(userId)
      return {
        id: u.id,
        username: u.username,
        email: u.email,
        avatar: u.avatar,
        bio: u.bio,
        followers: u.followersCount,
        following: u.followingCount,
        isFollowing: u.following
      }
    } catch {
      return null
    }
  }

  /**
   * 关注用户
   */
  async function follow(userId: string) {
    try {
      await userApi.followUser(userId)
      // 更新本地状态
      const target = users.value.find(u => u.id === userId)
      if (target) {
        target.followers++
        target.isFollowing = true
      }
      if (authStore.user) {
        authStore.user.following++
      }
    } catch (err) {
      console.error('关注失败:', err)
    }
  }

  /**
   * 取消关注
   */
  async function unfollow(userId: string) {
    try {
      await userApi.unfollowUser(userId)
      const target = users.value.find(u => u.id === userId)
      if (target) {
        target.followers--
        target.isFollowing = false
      }
      if (authStore.user) {
        authStore.user.following--
      }
    } catch (err) {
      console.error('取消关注失败:', err)
    }
  }

  /** 检查是否已关注 */
  function isFollowing(userId: string): boolean {
    return users.value.find(u => u.id === userId)?.isFollowing || false
  }

  /** 根据 ID 查找用户 */
  function getUserById(userId: string): User | undefined {
    return users.value.find(u => u.id === userId)
  }

  /** 合并用户列表（去重） */
  function mergeUsers(incoming: User[]) {
    const existingIds = new Set(users.value.map(u => u.id))
    const newUsers = incoming.filter(u => !existingIds.has(u.id))
    users.value.push(...newUsers)
  }

  return {
    users,
    searchQuery,
    isLoading,
    searchResults,
    searchUsersRemote,
    fetchUserProfile,
    follow,
    unfollow,
    isFollowing,
    getUserById
  }
})
