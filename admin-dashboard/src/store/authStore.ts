import { create } from 'zustand'
import type { LoginResponse } from '@/types/api'

interface AuthState {
  user: LoginResponse['user_info'] | null
  token: string | null
  refreshToken: string | null
  roles: string[]
  setAuth: (data: LoginResponse) => void
  logout: () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  token: null,
  refreshToken: null,
  roles: [],
  setAuth: (data) =>
    set({
      user: data.user_info,
      token: data.access_token,
      refreshToken: data.refresh_token,
      roles: data.user_info.roles,
    }),
  logout: () =>
    set({ user: null, token: null, refreshToken: null, roles: [] }),
}))
