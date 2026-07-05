import { describe, it, expect, vi, beforeAll } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import MainLayout from './MainLayout'
import { useAuthStore } from '@/store/authStore'

// Mock zustand
vi.mock('@/store/authStore', () => ({
  useAuthStore: vi.fn(),
}))

// Mock the logout API to avoid actual HTTP calls
vi.mock('@/api/auth', () => ({
  logout: vi.fn(),
}))

// Polyfill window.matchMedia for antd in jsdom
beforeAll(() => {
  Object.defineProperty(window, 'matchMedia', {
    writable: true,
    value: vi.fn().mockImplementation((query: string) => ({
      matches: false,
      media: query,
      onchange: null,
      addListener: vi.fn(),
      removeListener: vi.fn(),
      addEventListener: vi.fn(),
      removeEventListener: vi.fn(),
      dispatchEvent: vi.fn(),
    })),
  })

  // Polyfill ResizeObserver for antd
  class ResizeObserverMock {
    observe = vi.fn()
    unobserve = vi.fn()
    disconnect = vi.fn()
  }
  ;(window as any).ResizeObserver = ResizeObserverMock
})

describe('MainLayout', () => {
  it('should render header with museum name', () => {
    vi.mocked(useAuthStore).mockReturnValue({
      user: { id: 1, username: 'admin', nickname: 'Admin', avatar: null, roles: ['ADMIN'] },
      logout: vi.fn(),
    } as any)

    render(
      <MemoryRouter>
        <MainLayout />
      </MemoryRouter>,
    )
    expect(screen.getByText('Base Mums 博物馆')).toBeDefined()
  })

  it('should render sidebar menu items', () => {
    vi.mocked(useAuthStore).mockReturnValue({
      user: { id: 1, username: 'admin', nickname: 'Admin', avatar: null, roles: ['ADMIN'] },
      logout: vi.fn(),
    } as any)

    render(
      <MemoryRouter>
        <MainLayout />
      </MemoryRouter>,
    )
    expect(screen.getByText('仪表盘')).toBeDefined()
    expect(screen.getByText('用户管理')).toBeDefined()
  })
})
