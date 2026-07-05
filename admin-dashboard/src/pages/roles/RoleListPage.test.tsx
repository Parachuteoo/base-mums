import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import RoleListPage from './RoleListPage'

Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: vi.fn().mockImplementation((q: string) => ({
    matches: false,
    media: q,
    onchange: null,
    addListener: vi.fn(),
    removeListener: vi.fn(),
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
    dispatchEvent: vi.fn(),
  })),
})

vi.mock('@/api/roles', () => ({
  getRoles: vi.fn().mockResolvedValue({
    code: 200,
    data: {
      total: 1,
      records: [
        { id: 1, role_code: 'ADMIN', role_name: '管理员', description: null, status: 1, sort_order: 1 },
      ],
    },
  }),
  deleteRole: vi.fn().mockResolvedValue({ code: 200 }),
}))

describe('RoleListPage', () => {
  it('should render role table', async () => {
    render(
      <MemoryRouter>
        <RoleListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('ADMIN')).toBeDefined()
    })
  })

  it('should render add role button', async () => {
    render(
      <MemoryRouter>
        <RoleListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('新增角色')).toBeDefined()
    })
  })
})
