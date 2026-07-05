export interface Permission {
  id: number
  parent_id: number
  permission_code: string
  permission_name: string
  permission_type: number // 1=菜单, 2=按钮, 3=API
  sort_order: number
  children?: Permission[]
}

export interface CreatePermissionRequest {
  parent_id: number
  permission_code: string
  permission_name: string
  permission_type: number
  sort_order?: number
}

export interface UpdatePermissionRequest {
  permission_name?: string
  permission_type?: number
  sort_order?: number
}
