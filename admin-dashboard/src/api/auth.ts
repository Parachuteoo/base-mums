import { api, setToken, clearToken } from './client'
import type { ApiResponse, LoginResponse } from '@/types/api'
import type { User } from '@/types/user'

export async function login(
  username: string,
  password: string,
): Promise<ApiResponse<LoginResponse>> {
  const res = await api.post<ApiResponse<LoginResponse>>('/api/auth/login', {
    username,
    password,
  })
  if (res.data.code === 200) {
    setToken(res.data.data.access_token, res.data.data.refresh_token)
  }
  return res.data
}

export async function logout(): Promise<ApiResponse<null>> {
  const res = await api.post<ApiResponse<null>>('/api/auth/logout')
  clearToken()
  return res.data
}

export async function refreshToken(): Promise<ApiResponse<LoginResponse>> {
  const res = await api.post<ApiResponse<LoginResponse>>('/api/auth/refresh')
  if (res.data.code === 200) {
    setToken(res.data.data.access_token, res.data.data.refresh_token)
  }
  return res.data
}

export async function getCurrentUser(): Promise<ApiResponse<User>> {
  const res = await api.get<ApiResponse<User>>('/api/auth/me')
  return res.data
}
