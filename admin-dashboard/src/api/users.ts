import { api } from './client'
import type { ApiResponse, PageResult } from '@/types/api'
import type {
  User,
  UserQuery,
  CreateUserRequest,
  UpdateUserRequest,
  AssignRolesRequest,
  ResetPasswordRequest,
} from '@/types/user'
import type { Role } from '@/types/role'

export async function getUsers(query: UserQuery): Promise<ApiResponse<PageResult<User>>> {
  const res = await api.get<ApiResponse<PageResult<User>>>('/api/admin/users', { params: query })
  return res.data
}

export async function createUser(data: CreateUserRequest): Promise<ApiResponse<User>> {
  const res = await api.post<ApiResponse<User>>('/api/admin/users', data)
  return res.data
}

export async function updateUser(id: number, data: UpdateUserRequest): Promise<ApiResponse<User>> {
  const res = await api.put<ApiResponse<User>>(`/api/admin/users/${id}`, data)
  return res.data
}

export async function deleteUser(id: number): Promise<ApiResponse<null>> {
  const res = await api.delete<ApiResponse<null>>(`/api/admin/users/${id}`)
  return res.data
}

export async function getUserRoles(id: number): Promise<ApiResponse<Role[]>> {
  const res = await api.get<ApiResponse<Role[]>>(`/api/admin/users/${id}/roles`)
  return res.data
}

export async function assignUserRoles(
  id: number,
  data: AssignRolesRequest,
): Promise<ApiResponse<null>> {
  const res = await api.put<ApiResponse<null>>(`/api/admin/users/${id}/roles`, data)
  return res.data
}

export async function resetUserPassword(
  id: number,
  data: ResetPasswordRequest,
): Promise<ApiResponse<null>> {
  const res = await api.put<ApiResponse<null>>(`/api/admin/users/${id}/password`, data)
  return res.data
}
