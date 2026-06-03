/**
 * 认证 Store — 管理用户登录状态和用户信息
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/types/post'
import { loginApi, registerApi } from '@/api/auth'
import type { LoginParams, RegisterParams } from '@/api/auth'
import { getCurrentUser } from '@/api/users'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))
  const isLoggedIn = computed(() => !!token.value && !!user.value)

  /**
   * 登录
   */
  async function login(email: string, password: string): Promise<boolean> {
    try {
      const result = await loginApi({ email, password })
      token.value = result.token
      localStorage.setItem('token', result.token)
      localStorage.setItem('userId', result.user.id)

      // 转换后端用户格式到前端 User 格式
      user.value = {
        id: result.user.id,
        username: result.user.username,
        email: result.user.email,
        avatar: result.user.avatar,
        bio: result.user.bio,
        followers: result.user.followersCount,
        following: result.user.followingCount
      }
      return true
    } catch (err) {
      console.error('登录失败:', err)
      return false
    }
  }

  /**
   * 注册
   */
  async function register(data: RegisterParams): Promise<boolean> {
    try {
      const result = await registerApi(data)
      token.value = result.token
      localStorage.setItem('token', result.token)
      localStorage.setItem('userId', result.user.id)

      user.value = {
        id: result.user.id,
        username: result.user.username,
        email: result.user.email,
        avatar: result.user.avatar,
        bio: result.user.bio,
        followers: result.user.followersCount,
        following: result.user.followingCount
      }
      return true
    } catch (err) {
      console.error('注册失败:', err)
      return false
    }
  }

  /**
   * 退出登录
   */
  function logout() {
    user.value = null
    token.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
  }

  /**
   * 自动登录：页面刷新时从 localStorage 恢复登录状态
   */
  async function autoLogin() {
    const savedToken = localStorage.getItem('token')
    if (!savedToken) return

    token.value = savedToken
    try {
      const profile = await getCurrentUser()
      user.value = {
        id: profile.id,
        username: profile.username,
        email: profile.email,
        avatar: profile.avatar,
        bio: profile.bio,
        followers: profile.followersCount,
        following: profile.followingCount
      }
    } catch {
      // Token 过期或无效，清除登录状态
      logout()
    }
  }

  return {
    user,
    token,
    isLoggedIn,
    login,
    register,
    logout,
    autoLogin
  }
})
