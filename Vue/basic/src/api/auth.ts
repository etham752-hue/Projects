/**
 * 认证相关 API
 */
import apiClient from './client'
import type { UserResponse } from '@/types/post'

export interface LoginParams {
  email: string
  password: string
}

export interface RegisterParams {
  username: string
  email: string
  password: string
  bio?: string
}

export interface AuthResult {
  token: string
  user: UserResponse
}

/**
 * 登录
 */
export async function loginApi(params: LoginParams): Promise<AuthResult> {
  const res = await apiClient.post<any, { success: boolean; data: AuthResult; message: string }>(
    '/auth/login', params
  )
  if (!res.success) throw new Error(res.message)
  return res.data
}

/**
 * 注册
 */
export async function registerApi(params: RegisterParams): Promise<AuthResult> {
  const res = await apiClient.post<any, { success: boolean; data: AuthResult; message: string }>(
    '/auth/register', params
  )
  if (!res.success) throw new Error(res.message)
  return res.data
}
