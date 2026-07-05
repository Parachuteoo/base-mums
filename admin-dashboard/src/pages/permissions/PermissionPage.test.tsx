import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import PermissionPage from './PermissionPage'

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

vi.mock('@/api/permissions', () => ({
  getPermissionTree: vi.fn().mockResolvedValue({
    code: 200,
    data: [
      { id: 1, parent_id: 0, permission_code: 'user:list', permission_name: '用户列表', permission_type: 1, sort_order: 1 },
    ],
  }),
  deletePermission: vi.fn().mockResolvedValue({ code: 200 }),
}))

describe('PermissionPage', () => {
  it('should render permission tree', async () => {
    render(
      <MemoryRouter>
        <PermissionPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('新增根权限')).toBeDefined()
    })
  })
})
