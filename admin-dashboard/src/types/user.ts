export interface User {
  id: number
  username: string
  nickname: string
  email: string | null
  phone: string | null
  avatar: string | null
  status: number
  create_time: string
  role_codes: string[]
}

export interface UserQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  status?: number
}

export interface CreateUserRequest {
  username: string
  password: string
  nickname: string
  email?: string
  phone?: string
}

export interface UpdateUserRequest {
  nickname?: string
  email?: string
  phone?: string
  status?: number
}

export interface AssignRolesRequest {
  role_ids: number[]
}

export interface ResetPasswordRequest {
  new_password: string
}
