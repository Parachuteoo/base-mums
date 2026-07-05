import { api } from './client'
import type { ApiResponse, PageResult } from '@/types/api'
import type {
  Role,
  RoleQuery,
  CreateRoleRequest,
  UpdateRoleRequest,
  AssignPermissionsRequest,
} from '@/types/role'
import type { Permission } from '@/types/permission'

export async function getRoles(query: RoleQuery): Promise<ApiResponse<PageResult<Role>>> {
  const res = await api.get<ApiResponse<PageResult<Role>>>('/api/admin/roles', { params: query })
  return res.data
}

export async function getAllRoles(): Promise<ApiResponse<Role[]>> {
  const res = await api.get<ApiResponse<Role[]>>('/api/admin/roles/all')
  return res.data
}

export async function createRole(data: CreateRoleRequest): Promise<ApiResponse<Role>> {
  const res = await api.post<ApiResponse<Role>>('/api/admin/roles', data)
  return res.data
}

export async function updateRole(id: number, data: UpdateRoleRequest): Promise<ApiResponse<Role>> {
  const res = await api.put<ApiResponse<Role>>(`/api/admin/roles/${id}`, data)
  return res.data
}

export async function deleteRole(id: number): Promise<ApiResponse<null>> {
  const res = await api.delete<ApiResponse<null>>(`/api/admin/roles/${id}`)
  return res.data
}

export async function getRolePermissions(id: number): Promise<ApiResponse<Permission[]>> {
  const res = await api.get<ApiResponse<Permission[]>>(`/api/admin/roles/${id}/permissions`)
  return res.data
}

export async function assignRolePermissions(
  id: number,
  data: AssignPermissionsRequest,
): Promise<ApiResponse<null>> {
  const res = await api.put<ApiResponse<null>>(`/api/admin/roles/${id}/permissions`, data)
  return res.data
}
