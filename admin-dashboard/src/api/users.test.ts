import { describe, it, expect, vi, beforeEach } from 'vitest'
import { api } from './client'

vi.mock('./client', () => ({
  api: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  },
}))

describe('Users API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('getUsers should GET with query params', async () => {
    vi.mocked(api.get).mockResolvedValue({ data: { code: 200, data: {} } })

    // Test by importing dynamically after mock is set up
    const { getUsers } = await import('./users')
    await getUsers({ pageNum: 1, pageSize: 10, keyword: 'test' })

    expect(api.get).toHaveBeenCalledWith('/api/admin/users', {
      params: { pageNum: 1, pageSize: 10, keyword: 'test' },
    })
  })

  it('createUser should POST with body', async () => {
    vi.mocked(api.post).mockResolvedValue({ data: { code: 200, data: {} } })
    const { createUser } = await import('./users')
    await createUser({ username: 'new', password: 'pwd', nickname: 'nn' })

    expect(api.post).toHaveBeenCalledWith('/api/admin/users', {
      username: 'new',
      password: 'pwd',
      nickname: 'nn',
    })
  })

  it('deleteUser should DELETE with id', async () => {
    vi.mocked(api.delete).mockResolvedValue({ data: { code: 200, data: null } })
    const { deleteUser } = await import('./users')
    await deleteUser(1)

    expect(api.delete).toHaveBeenCalledWith('/api/admin/users/1')
  })
})
