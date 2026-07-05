import { describe, it, expect } from 'vitest'
import { routes } from '@/router'

describe('App router', () => {
  it('should define routes for all core paths', () => {
    const pathSet = new Set(routes.map((r: { path?: string }) => r.path))
    expect(pathSet.has('/login')).toBe(true)
    expect(pathSet.has('/dashboard')).toBe(true)
    expect(pathSet.has('/403')).toBe(true)
    expect(pathSet.has('/users')).toBe(true)
    expect(pathSet.has('/roles')).toBe(true)
    expect(pathSet.has('/permissions')).toBe(true)
    expect(pathSet.has('/exhibitions')).toBe(true)
    expect(pathSet.has('/timeslots')).toBe(true)
    expect(pathSet.has('/ticket-prices')).toBe(true)
  })
})
