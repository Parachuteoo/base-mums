export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  success: boolean
  timestamp?: number
}

export interface PageResult<T> {
  total: number
  page_num: number
  page_size: number
  records: T[]
}

export interface LoginResponse {
  access_token: string
  refresh_token: string
  token_type: string
  expires_in: number
  user_info: {
    id: number
    username: string
    nickname: string
    avatar: string | null
    roles: string[]
  }
}
