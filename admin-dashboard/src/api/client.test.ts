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

  it('should register request interceptor', async () => {
    // Verify interceptors are registered
    expect(api.interceptors.request.handlers?.length ?? 0).toBeGreaterThan(0)
    expect(api.interceptors.response.handlers?.length ?? 0).toBeGreaterThan(0)
  })
})
