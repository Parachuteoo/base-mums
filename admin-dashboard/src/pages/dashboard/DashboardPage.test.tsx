import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import DashboardPage from './DashboardPage'
import { useAuthStore } from '@/store/authStore'

// Ant Design components need matchMedia in jsdom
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

vi.mock('@/store/authStore', () => ({
  useAuthStore: vi.fn(),
}))

describe('DashboardPage', () => {
  it('should render welcome message with user nickname', () => {
    // Simulate Zustand selector pattern: useAuthStore(selector) invokes selector with state
    vi.mocked(useAuthStore).mockImplementation((selector: any) => {
      const state = { user: { nickname: 'Admin' } }
      return selector ? selector(state) : state
    })

    render(
      <MemoryRouter>
        <DashboardPage />
      </MemoryRouter>,
    )
    expect(screen.getByText(/Admin/)).toBeDefined()
  })
})
