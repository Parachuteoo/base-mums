import { describe, it, expect, beforeEach } from 'vitest'
import { useAuthStore } from './authStore'

describe('authStore', () => {
  beforeEach(() => {
    useAuthStore.setState({
      user: null,
      token: null,
      refreshToken: null,
      roles: [],
    })
    localStorage.clear()
  })

  it('should have empty initial state', () => {
    const state = useAuthStore.getState()
    expect(state.user).toBeNull()
    expect(state.token).toBeNull()
    expect(state.roles).toEqual([])
  })

  it('setAuth should set user, token, and roles', () => {
    useAuthStore.getState().setAuth({
      access_token: 'at',
      refresh_token: 'rt',
      token_type: 'Bearer',
      expires_in: 3600,
      user_info: { id: 1, username: 'admin', nickname: 'Admin', avatar: null, roles: ['ADMIN'] },
    })
    const state = useAuthStore.getState()
    expect(state.token).toBe('at')
    expect(state.user?.username).toBe('admin')
    expect(state.roles).toContain('ADMIN')
  })

  it('logout should clear state', () => {
    useAuthStore.getState().setAuth({
      access_token: 'at',
      refresh_token: 'rt',
      token_type: 'Bearer',
      expires_in: 3600,
      user_info: { id: 1, username: 'admin', nickname: 'Admin', avatar: null, roles: [] },
    })
    useAuthStore.getState().logout()
    const state = useAuthStore.getState()
    expect(state.token).toBeNull()
    expect(state.user).toBeNull()
  })
})
