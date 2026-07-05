import { describe, it, expect, vi, beforeEach } from 'vitest'
import { login, logout, refreshToken, getCurrentUser } from './auth'
import { api } from './client'

vi.mock('./client', () => ({
  api: {
    post: vi.fn(),
    get: vi.fn(),
  },
  setToken: vi.fn(),
  clearToken: vi.fn(),
  getRefreshToken: vi.fn(() => 'mock-refresh'),
}))

describe('Auth API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('login should POST to /api/auth/login', async () => {
    vi.mocked(api.post).mockResolvedValue({
      data: { code: 200, data: { access_token: 'at', refresh_token: 'rt', user_info: {} } },
    })
    await login('admin', 'admin123')
    expect(api.post).toHaveBeenCalledWith('/api/auth/login', {
      username: 'admin',
      password: 'admin123',
    })
  })

  it('logout should POST to /api/auth/logout', async () => {
    vi.mocked(api.post).mockResolvedValue({ data: { code: 200 } })
    await logout()
    expect(api.post).toHaveBeenCalledWith('/api/auth/logout')
  })

  it('getCurrentUser should GET /api/auth/me', async () => {
    vi.mocked(api.get).mockResolvedValue({ data: { code: 200, data: {} } })
    await getCurrentUser()
    expect(api.get).toHaveBeenCalledWith('/api/auth/me')
  })
})
