export interface Role {
  id: number
  role_code: string
  role_name: string
  description: string | null
  status: number
  sort_order: number
}

export interface RoleQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
}

export interface CreateRoleRequest {
  role_code: string
  role_name: string
  description?: string
  sort_order?: number
}

export interface UpdateRoleRequest {
  role_name?: string
  description?: string
  sort_order?: number
}

export interface AssignPermissionsRequest {
  permission_ids: number[]
}
