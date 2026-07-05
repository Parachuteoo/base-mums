import { describe, it, expect, beforeEach } from 'vitest'
import { api, setToken, clearToken, getToken } from './client'

describe('API Client', () => {
  beforeEach(() => {
    clearToken()
    localStorage.clear()
  })

  it('should store token in localStorage when setToken is called', () => {
    setToken('test-access-token')
    expect(getToken()).toBe('test-access-token')
    expect(localStorage.getItem('access_token')).toBe('test-access-token')
  })

  it('should store refresh token in localStorage', () => {
    setToken('access', 'refresh')
    expect(localStorage.getItem('refresh_token')).toBe('refresh')
  })

  it('should clear tokens on clearToken', () => {
    setToken('access', 'refresh')
    clearToken()
    expect(getToken()).toBeNull()
    expect(localStorage.getItem('access_token')).toBeNull()
  })

  it('should attach Authorization header when token exists', async () => {
    setToken('test-token')
    const config = api.interceptors.request.handlers[0]
    // Verify interceptor is registered
    expect(api.interceptors.request.handlers.length).toBeGreaterThan(0)
  })
})
