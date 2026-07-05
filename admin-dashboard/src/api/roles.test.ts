import { describe, it, expect, vi, beforeEach } from 'vitest'
import { api } from './client'

vi.mock('./client', () => ({ api: { get: vi.fn(), post: vi.fn(), put: vi.fn(), delete: vi.fn() } }))

describe('Roles API', () => {
  beforeEach(() => vi.clearAllMocks())

  it('getRoles should GET with query params', async () => {
    vi.mocked(api.get).mockResolvedValue({ data: { code: 200, data: {} } })
    const { getRoles } = await import('./roles')
    await getRoles({ pageNum: 1, pageSize: 10 })
    expect(api.get).toHaveBeenCalledWith('/api/admin/roles', { params: { pageNum: 1, pageSize: 10 } })
  })

  it('getAllRoles should GET /api/admin/roles/all', async () => {
    vi.mocked(api.get).mockResolvedValue({ data: { code: 200, data: [] } })
    const { getAllRoles } = await import('./roles')
    await getAllRoles()
    expect(api.get).toHaveBeenCalledWith('/api/admin/roles/all')
  })

  it('assignRolePermissions should PUT with permission_ids', async () => {
    vi.mocked(api.put).mockResolvedValue({ data: { code: 200 } })
    const { assignRolePermissions } = await import('./roles')
    await assignRolePermissions(1, { permission_ids: [1, 2, 3] })
    expect(api.put).toHaveBeenCalledWith('/api/admin/roles/1/permissions', { permission_ids: [1, 2, 3] })
  })
})
