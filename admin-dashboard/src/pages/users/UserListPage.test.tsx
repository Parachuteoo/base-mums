import { describe, it, expect, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import UserListPage from './UserListPage'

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

vi.mock('@/api/users', () => ({
  getUsers: vi.fn().mockResolvedValue({
    code: 200,
    data: {
      total: 1,
      page_num: 1,
      page_size: 10,
      records: [
        {
          id: 1,
          username: 'admin',
          nickname: 'Admin',
          email: null,
          phone: null,
          avatar: null,
          status: 1,
          create_time: '2026-07-01 12:00:00',
          role_codes: ['ADMIN'],
        },
      ],
    },
  }),
  deleteUser: vi.fn().mockResolvedValue({ code: 200 }),
}))

describe('UserListPage', () => {
  it('should render user table', async () => {
    render(
      <MemoryRouter>
        <UserListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('admin')).toBeDefined()
    })
  })

  it('should render add user button', async () => {
    render(
      <MemoryRouter>
        <UserListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('新增用户')).toBeDefined()
    })
  })
})
