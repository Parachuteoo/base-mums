import { api } from './client'
import type { ApiResponse, PageResult } from '@/types/api'
import type {
  Permission,
  CreatePermissionRequest,
  UpdatePermissionRequest,
} from '@/types/permission'

export async function getPermissionTree(): Promise<ApiResponse<Permission[]>> {
  const res = await api.get<ApiResponse<Permission[]>>('/api/admin/permissions/tree')
  return res.data
}

export async function getAllPermissions(): Promise<ApiResponse<Permission[]>> {
  const res = await api.get<ApiResponse<Permission[]>>('/api/admin/permissions/all')
  return res.data
}

export async function getPermissions(params: {
  pageNum?: number
  pageSize?: number
}): Promise<ApiResponse<PageResult<Permission>>> {
  const res = await api.get<ApiResponse<PageResult<Permission>>>('/api/admin/permissions', { params })
  return res.data
}

export async function createPermission(
  data: CreatePermissionRequest,
): Promise<ApiResponse<Permission>> {
  const res = await api.post<ApiResponse<Permission>>('/api/admin/permissions', data)
  return res.data
}

export async function updatePermission(
  id: number,
  data: UpdatePermissionRequest,
): Promise<ApiResponse<Permission>> {
  const res = await api.put<ApiResponse<Permission>>(`/api/admin/permissions/${id}`, data)
  return res.data
}

export async function deletePermission(id: number): Promise<ApiResponse<null>> {
  const res = await api.delete<ApiResponse<null>>(`/api/admin/permissions/${id}`)
  return res.data
}
