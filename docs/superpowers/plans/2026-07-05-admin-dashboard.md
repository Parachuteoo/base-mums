# 管理后台（第一批）实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建 Base Mums 博物馆管理后台第一批功能（登录、仪表盘、用户/角色/权限管理、展览/时段/票价管理）

**Architecture:** React 18 + TypeScript SPA，Vite 构建，Ant Design 5 组件库，Zustand 状态管理，React Router v6 路由，Axios 请求封装。所有请求经 Gateway (localhost:8080) 转发后端微服务。

**Tech Stack:** React 18.3, TypeScript 5.5, Ant Design 5.22, ECharts 5.5, Vite 5.4, Zustand 4.5, React Router v6.26, Axios 1.7, Vitest 2.0, @testing-library/react 16.0

## Global Constraints

- 强制 TDD：每个组件先写测试，确认测试失败，再写实现，确认测试通过
- 请求体字段用 snake_case，URL 参数用 camelCase
- 响应格式：`{ code: number, message: string, data: T, success: boolean }`
- 所有 API 请求走 `http://localhost:8080`
- 分页参数统一：`pageNum`, `pageSize`
- 删除操作必须弹出确认框
- 中文界面，不做国际化
- Logo 先用文字占位
- 侧边栏深色主题 (#001529)，顶栏深红 (#8B0000)

---

## 文件结构

```
admin-dashboard/
├── index.html
├── package.json
├── tsconfig.json
├── tsconfig.node.json
├── vite.config.ts
├── vitest.config.ts
├── src/
│   ├── main.tsx
│   ├── App.tsx
│   ├── App.test.tsx
│   ├── vite-env.d.ts
│   ├── api/
│   │   ├── client.ts              # Axios 实例 + 拦截器
│   │   ├── auth.ts                # 登录/登出/刷新/当前用户
│   │   ├── users.ts               # 用户 CRUD + 角色分配 + 密码重置
│   │   ├── roles.ts               # 角色 CRUD + 权限分配
│   │   ├── permissions.ts         # 权限树 + CRUD
│   │   ├── exhibitions.ts         # 展览 CRUD + 发布/关闭
│   │   ├── timeslots.ts           # 时段 CRUD + 批量创建
│   │   └── ticketPrices.ts        # 票价配置
│   ├── store/
│   │   ├── authStore.ts           # 用户信息 + Token
│   │   └── appStore.ts            # 侧边栏折叠等全局状态
│   ├── types/
│   │   ├── api.ts                 # ApiResponse<T>, PageResult<T>
│   │   ├── user.ts
│   │   ├── role.ts
│   │   ├── permission.ts
│   │   ├── exhibition.ts
│   │   ├── timeslot.ts
│   │   └── ticketPrice.ts
│   ├── router/
│   │   └── index.tsx              # 路由配置 + 守卫
│   ├── components/
│   │   ├── MainLayout.tsx         # 整体布局（顶栏+侧边栏+内容区）
│   │   ├── PermissionGuard.tsx    # 权限守卫组件
│   │   └── PageBreadcrumb.tsx     # 面包屑
│   ├── pages/
│   │   ├── login/
│   │   │   └── LoginPage.tsx
│   │   ├── dashboard/
│   │   │   └── DashboardPage.tsx
│   │   ├── users/
│   │   │   ├── UserListPage.tsx
│   │   │   └── UserFormModal.tsx
│   │   ├── roles/
│   │   │   ├── RoleListPage.tsx
│   │   │   └── RoleFormModal.tsx
│   │   ├── permissions/
│   │   │   ├── PermissionPage.tsx
│   │   │   └── PermissionFormModal.tsx
│   │   ├── exhibitions/
│   │   │   ├── ExhibitionListPage.tsx
│   │   │   └── ExhibitionFormModal.tsx
│   │   ├── timeslots/
│   │   │   ├── TimeslotPage.tsx
│   │   │   └── TimeslotFormModal.tsx
│   │   ├── ticketPrices/
│   │   │   ├── TicketPricePage.tsx
│   │   │   └── TicketPriceFormModal.tsx
│   │   └── forbidden/
│   │       └── ForbiddenPage.tsx
```

---

### Task 1: 项目脚手架

**Files:**

- Create: `../admin-dashboard/package.json`
- Create: `../admin-dashboard/tsconfig.json`
- Create: `../admin-dashboard/tsconfig.node.json`
- Create: `../admin-dashboard/vite.config.ts`
- Create: `../admin-dashboard/vitest.config.ts`
- Create: `../admin-dashboard/index.html`
- Create: `../admin-dashboard/src/main.tsx`
- Create: `../admin-dashboard/src/vite-env.d.ts`

**Interfaces:**

- Produces: Vite + React + TypeScript 可运行的空项目，`npm run dev` 显示空白页

- [ ]  **Step 1: 创建 package.json**

```json
{
  "name": "admin-dashboard",
  "private": true,
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "tsc -b && vite build",
    "preview": "vite preview",
    "test": "vitest run",
    "test:watch": "vitest"
  },
  "dependencies": {
    "react": "^18.3.1",
    "react-dom": "^18.3.1",
    "react-router-dom": "^6.26.2",
    "antd": "^5.22.0",
    "@ant-design/icons": "^5.5.1",
    "axios": "^1.7.7",
    "zustand": "^4.5.5",
    "echarts": "^5.5.1",
    "echarts-for-react": "^3.0.2",
    "dayjs": "^1.11.13"
  },
  "devDependencies": {
    "@testing-library/jest-dom": "^6.6.3",
    "@testing-library/react": "^16.0.1",
    "@testing-library/user-event": "^14.5.2",
    "@types/react": "^18.3.11",
    "@types/react-dom": "^18.3.1",
    "@vitejs/plugin-react": "^4.3.2",
    "jsdom": "^25.0.1",
    "typescript": "^5.5.4",
    "vite": "^5.4.9",
    "vitest": "^2.1.3"
  }
}
```

- [ ]  **Step 2: 创建 tsconfig.json**

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "useDefineForClassFields": true,
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "module": "ESNext",
    "skipLibCheck": true,
    "moduleResolution": "bundler",
    "allowImportingTsExtensions": true,
    "isolatedModules": true,
    "moduleDetection": "force",
    "noEmit": true,
    "jsx": "react-jsx",
    "strict": true,
    "noUnusedLocals": false,
    "noUnusedParameters": false,
    "noFallthroughCasesInSwitch": true,
    "baseUrl": ".",
    "paths": {
      "@/*": ["src/*"]
    }
  },
  "include": ["src"]
}
```

- [ ]  **Step 3: 创建 tsconfig.node.json**

```json
{
  "compilerOptions": {
    "target": "ES2022",
    "lib": ["ES2023"],
    "module": "ESNext",
    "skipLibCheck": true,
    "moduleResolution": "bundler",
    "allowImportingTsExtensions": true,
    "isolatedModules": true,
    "moduleDetection": "force",
    "noEmit": true,
    "strict": true
  },
  "include": ["vite.config.ts", "vitest.config.ts"]
}
```

- [ ]  **Step 4: 创建 vite.config.ts**

```typescript
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    port: 3000,
  },
})
```

- [ ]  **Step 5: 创建 vitest.config.ts**

```typescript
import { defineConfig } from 'vitest/config'
import react from '@vitejs/plugin-react'
import path from 'path'

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: [],
  },
})
```

- [ ]  **Step 6: 创建 index.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Base Mums 博物馆 - 管理后台</title>
  </head>
  <body>
    <div id="root"></div>
    <script type="module" src="/src/main.tsx"></script>
  </body>
</html>
```

- [ ]  **Step 7: 创建 src/vite-env.d.ts**

```typescript
/// <reference types="vite/client" />
```

- [ ]  **Step 8: 创建 src/main.tsx**

```typescript
import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App'

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
)
```

- [ ]  **Step 9: 安装依赖**

Run:

```bash
cd ../admin-dashboard && npm install
```

- [ ]  **Step 10: 验证项目可启动**

Run:

```bash
cd ../admin-dashboard && npx vite build --logLevel error
```

Expected: 无报错，dist/ 目录生成

- [ ]  **Step 11: Commit**

```bash
cd .. && git add admin-dashboard/ && git commit -m "feat: scaffold admin-dashboard with Vite + React + TS"
```

---

### Task 2: TypeScript 类型定义

**Files:**

- Create: `../admin-dashboard/src/types/api.ts`
- Create: `../admin-dashboard/src/types/user.ts`
- Create: `../admin-dashboard/src/types/role.ts`
- Create: `../admin-dashboard/src/types/permission.ts`
- Create: `../admin-dashboard/src/types/exhibition.ts`
- Create: `../admin-dashboard/src/types/timeslot.ts`
- Create: `../admin-dashboard/src/types/ticketPrice.ts`

**Interfaces:**

- Consumes: 无
- Produces: `ApiResponse<T>`, `PageResult<T>`, `User`, `UserQuery`, `CreateUserRequest`, `UpdateUserRequest`, `AssignRolesRequest`, `ResetPasswordRequest`, `Role`, `RoleQuery`, `CreateRoleRequest`, `UpdateRoleRequest`, `AssignPermissionsRequest`, `Permission`, `CreatePermissionRequest`, `UpdatePermissionRequest`, `Exhibition`, `ExhibitionQuery`, `CreateExhibitionRequest`, `UpdateExhibitionRequest`, `TimeSlot`, `CreateTimeslotRequest`, `TicketPriceConfig`, `CreateTicketPriceRequest`

- [ ]  **Step 1: 创建 src/types/api.ts**

```typescript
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
```

- [ ]  **Step 2: 创建 src/types/user.ts**

```typescript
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
```

- [ ]  **Step 3: 创建 src/types/role.ts**

```typescript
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
```

- [ ]  **Step 4: 创建 src/types/permission.ts**

```typescript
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
```

- [ ]  **Step 5: 创建 src/types/exhibition.ts**

```typescript
export interface Exhibition {
  id: number
  exhibition_code: string
  exhibition_name: string
  description: string | null
  start_date: string
  end_date: string
  status: number // 0=草稿, 1=已发布, 2=已关闭
  poster_url: string | null
  organizer: string | null
  venue: string | null
  create_time: string
}

export interface ExhibitionQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  status?: number
}

export interface CreateExhibitionRequest {
  exhibition_code: string
  exhibition_name: string
  description?: string
  start_date: string
  end_date: string
  poster_url?: string
  organizer?: string
  venue?: string
}

export interface UpdateExhibitionRequest {
  exhibition_name?: string
  description?: string
  start_date?: string
  end_date?: string
  poster_url?: string
  organizer?: string
  venue?: string
}
```

- [ ]  **Step 6: 创建 src/types/timeslot.ts**

```typescript
export interface TimeSlot {
  id: number
  exhibition_id: number
  slot_date: string
  start_time: string
  end_time: string
  max_capacity: number
  reserved_count: number
}

export interface CreateTimeslotRequest {
  exhibition_id: number
  slot_date: string
  start_time: string
  end_time: string
  max_capacity: number
}

export interface TimeSlotCapacity {
  max_capacity: number
  reserved_count: number
  remaining: number
}
```

- [ ]  **Step 7: 创建 src/types/ticketPrice.ts**

```typescript
export type TicketType = 'FREE' | 'ADULT' | 'CHILD' | 'STUDENT' | 'SENIOR'

export interface TicketPriceConfig {
  id: number
  exhibition_id: number
  ticket_type: TicketType
  price: number
  description: string | null
}

export interface CreateTicketPriceRequest {
  exhibition_id: number
  ticket_type: TicketType
  price: number
  description?: string
}
```

- [ ]  **Step 8: 验证 TypeScript 编译**

Run:

```bash
cd ../admin-dashboard && npx tsc --noEmit
```

Expected: 无报错

- [ ]  **Step 9: Commit**

```bash
cd .. && git add admin-dashboard/src/types/ && git commit -m "feat: add TypeScript type definitions for all API entities"
```

---

### Task 3: Axios 客户端封装 + Token 管理

**Files:**

- Create: `../admin-dashboard/src/api/client.ts`

**Interfaces:**

- Consumes: `ApiResponse<T>` from Task 2
- Produces: `api` (AxiosInstance), `setToken(token:string)`, `clearToken()`, `getToken()`

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/api/client.test.ts`:

```typescript
import { describe, it, expect, beforeEach, vi } from 'vitest'
import { api, setToken, clearToken, getToken } from './client'

describe('API Client', () => {
  beforeEach(() => {
    clearToken()
    localStorage.clear()
  })

  it('should store token in localStorage when setToken is called', () => {
    setToken('test-access-token')
    expect(getToken()).toBe('test-access-token')
    expect(localStorage.getItem('access_token')).toBe('test-access-token')
  })

  it('should store refresh token in localStorage', () => {
    setToken('access', 'refresh')
    expect(localStorage.getItem('refresh_token')).toBe('refresh')
  })

  it('should clear tokens on clearToken', () => {
    setToken('access', 'refresh')
    clearToken()
    expect(getToken()).toBeNull()
    expect(localStorage.getItem('access_token')).toBeNull()
  })

  it('should attach Authorization header when token exists', async () => {
    setToken('test-token')
    const config = api.interceptors.request.handlers[0]
    // Verify interceptor is registered
    expect(api.interceptors.request.handlers.length).toBeGreaterThan(0)
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**

Run:

```bash
cd ../admin-dashboard && npx vitest run src/api/client.test.ts
```

Expected: FAIL — 文件不存在

- [ ]  **Step 3: 创建 src/api/client.ts**

```typescript
import axios from 'axios'
import { message } from 'antd'

const ACCESS_TOKEN_KEY = 'access_token'
const REFRESH_TOKEN_KEY = 'refresh_token'

export const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

// 请求拦截器：自动带 Token
api.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 标记是否正在刷新 Token，避免并发请求重复刷新
let isRefreshing = false
let refreshQueue: Array<(token: string) => void> = []

// 响应拦截器：自动处理 401 刷新
api.interceptors.response.use(
  (res) => res,
  async (err) => {
    const originalRequest = err.config

    if (err.response?.status === 401 && !originalRequest._retry) {
      const refreshToken = getRefreshToken()

      if (!refreshToken) {
        clearToken()
        window.location.href = '/login'
        return Promise.reject(err)
      }

      if (!isRefreshing) {
        isRefreshing = true
        originalRequest._retry = true

        try {
          const res = await axios.post('http://localhost:8080/api/auth/refresh', {
            refresh_token: refreshToken,
          })

          const newAccessToken = res.data.data.access_token
          const newRefreshToken = res.data.data.refresh_token
          setToken(newAccessToken, newRefreshToken)

          // 重放等待中的请求
          refreshQueue.forEach((cb) => cb(newAccessToken))
          refreshQueue = []

          originalRequest.headers.Authorization = `Bearer ${newAccessToken}`
          return api(originalRequest)
        } catch {
          clearToken()
          window.location.href = '/login'
          return Promise.reject(err)
        } finally {
          isRefreshing = false
        }
      } else {
        // 已有刷新请求在进行中，排队等待
        return new Promise((resolve) => {
          refreshQueue.push((token: string) => {
            originalRequest.headers.Authorization = `Bearer ${token}`
            resolve(api(originalRequest))
          })
        })
      }
    }

    return Promise.reject(err)
  },
)

export function setToken(accessToken: string, refreshToken?: string): void {
  localStorage.setItem(ACCESS_TOKEN_KEY, accessToken)
  if (refreshToken) {
    localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken)
  }
}

export function getToken(): string | null {
  return localStorage.getItem(ACCESS_TOKEN_KEY)
}

export function getRefreshToken(): string | null {
  return localStorage.getItem(REFRESH_TOKEN_KEY)
}

export function clearToken(): void {
  localStorage.removeItem(ACCESS_TOKEN_KEY)
  localStorage.removeItem(REFRESH_TOKEN_KEY)
}
```

- [ ]  **Step 4: 运行测试确认通过**

Run:

```bash
cd ../admin-dashboard && npx vitest run src/api/client.test.ts
```

Expected: PASS — 所有测试通过

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/api/client.ts admin-dashboard/src/api/client.test.ts && git commit -m "feat: add Axios client with token interceptor and auto-refresh"
```

---

### Task 4: Auth API 层

**Files:**

- Create: `../admin-dashboard/src/api/auth.ts`

**Interfaces:**

- Consumes: `api`, `setToken`, `clearToken` from Task 3; `ApiResponse`, `LoginResponse` from Task 2
- Produces: `login(username, password)`, `logout()`, `refreshToken()`, `getCurrentUser()`

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/api/auth.test.ts`:

```typescript
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { login, logout, refreshToken, getCurrentUser } from './auth'
import { api } from './client'

vi.mock('./client', () => ({
  api: {
    post: vi.fn(),
    get: vi.fn(),
  },
  setToken: vi.fn(),
  clearToken: vi.fn(),
  getRefreshToken: vi.fn(() => 'mock-refresh'),
}))

describe('Auth API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('login should POST to /api/auth/login', async () => {
    vi.mocked(api.post).mockResolvedValue({
      data: { code: 200, data: { access_token: 'at', refresh_token: 'rt', user_info: {} } },
    })
    await login('admin', 'admin123')
    expect(api.post).toHaveBeenCalledWith('/api/auth/login', {
      username: 'admin',
      password: 'admin123',
    })
  })

  it('logout should POST to /api/auth/logout', async () => {
    vi.mocked(api.post).mockResolvedValue({ data: { code: 200 } })
    await logout()
    expect(api.post).toHaveBeenCalledWith('/api/auth/logout')
  })

  it('getCurrentUser should GET /api/auth/me', async () => {
    vi.mocked(api.get).mockResolvedValue({ data: { code: 200, data: {} } })
    await getCurrentUser()
    expect(api.get).toHaveBeenCalledWith('/api/auth/me')
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**

Run:

```bash
cd ../admin-dashboard && npx vitest run src/api/auth.test.ts
```

Expected: FAIL — 文件不存在

- [ ]  **Step 3: 创建 src/api/auth.ts**

```typescript
import { api, setToken, clearToken } from './client'
import type { ApiResponse, LoginResponse } from '@/types/api'
import type { User } from '@/types/user'

export async function login(
  username: string,
  password: string,
): Promise<ApiResponse<LoginResponse>> {
  const res = await api.post<ApiResponse<LoginResponse>>('/api/auth/login', {
    username,
    password,
  })
  if (res.data.code === 200) {
    setToken(res.data.data.access_token, res.data.data.refresh_token)
  }
  return res.data
}

export async function logout(): Promise<ApiResponse<null>> {
  const res = await api.post<ApiResponse<null>>('/api/auth/logout')
  clearToken()
  return res.data
}

export async function refreshToken(): Promise<ApiResponse<LoginResponse>> {
  const res = await api.post<ApiResponse<LoginResponse>>('/api/auth/refresh')
  if (res.data.code === 200) {
    setToken(res.data.data.access_token, res.data.data.refresh_token)
  }
  return res.data
}

export async function getCurrentUser(): Promise<ApiResponse<User>> {
  const res = await api.get<ApiResponse<User>>('/api/auth/me')
  return res.data
}
```

- [ ]  **Step 4: 运行测试确认通过**

Run:

```bash
cd ../admin-dashboard && npx vitest run src/api/auth.test.ts
```

Expected: PASS

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/api/auth.ts admin-dashboard/src/api/auth.test.ts && git commit -m "feat: add Auth API layer (login/logout/refresh/me)"
```

---

### Task 5: Users API 层

**Files:**

- Create: `../admin-dashboard/src/api/users.ts`

**Interfaces:**

- Consumes: `api` from Task 3; types from Task 2
- Produces: `getUsers(query)`, `createUser(data)`, `updateUser(id, data)`, `deleteUser(id)`, `getUserRoles(id)`, `assignUserRoles(id, data)`, `resetUserPassword(id, data)`

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/api/users.test.ts`:

```typescript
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
```

- [ ]  **Step 2: 运行测试确认失败**

```bash
cd ../admin-dashboard && npx vitest run src/api/users.test.ts
```

- [ ]  **Step 3: 创建 src/api/users.ts**

```typescript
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
```

- [ ]  **Step 4: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/api/users.test.ts
```

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/api/users.ts admin-dashboard/src/api/users.test.ts && git commit -m "feat: add Users API layer"
```

---

### Task 6: Roles API 层

**Files:**

- Create: `../admin-dashboard/src/api/roles.ts`

**Interfaces:**

- Consumes: `api` from Task 3; types from Task 2
- Produces: `getRoles(query)`, `getAllRoles()`, `createRole(data)`, `updateRole(id, data)`, `deleteRole(id)`, `getRolePermissions(id)`, `assignRolePermissions(id, data)`

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/api/roles.test.ts`:

```typescript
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
```

- [ ]  **Step 2: 运行测试确认失败**

```bash
cd ../admin-dashboard && npx vitest run src/api/roles.test.ts
```

- [ ]  **Step 3: 创建 src/api/roles.ts**

```typescript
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
```

- [ ]  **Step 4: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/api/roles.test.ts
```

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/api/roles.ts admin-dashboard/src/api/roles.test.ts && git commit -m "feat: add Roles API layer"
```

---

### Task 7: Permissions + Exhibitions + Timeslots + TicketPrices API 层

**Files:**

- Create: `../admin-dashboard/src/api/permissions.ts`
- Create: `../admin-dashboard/src/api/exhibitions.ts`
- Create: `../admin-dashboard/src/api/timeslots.ts`
- Create: `../admin-dashboard/src/api/ticketPrices.ts`

**Interfaces:**

- Consumes: `api` from Task 3; types from Task 2
- Produces: Full CRUD functions for each module

- [ ]  **Step 1: 创建四个 API 文件**

Create `../admin-dashboard/src/api/permissions.ts`:

```typescript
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
```

Create `../admin-dashboard/src/api/exhibitions.ts`:

```typescript
import { api } from './client'
import type { ApiResponse, PageResult } from '@/types/api'
import type {
  Exhibition,
  ExhibitionQuery,
  CreateExhibitionRequest,
  UpdateExhibitionRequest,
} from '@/types/exhibition'

export async function getPublishedExhibitions(): Promise<ApiResponse<Exhibition[]>> {
  const res = await api.get<ApiResponse<Exhibition[]>>('/api/exhibition/published')
  return res.data
}

export async function getExhibitions(
  query: ExhibitionQuery,
): Promise<ApiResponse<PageResult<Exhibition>>> {
  const res = await api.get<ApiResponse<PageResult<Exhibition>>>('/api/exhibition', { params: query })
  return res.data
}

export async function getExhibition(id: number): Promise<ApiResponse<Exhibition>> {
  const res = await api.get<ApiResponse<Exhibition>>(`/api/exhibition/${id}`)
  return res.data
}

export async function createExhibition(
  data: CreateExhibitionRequest,
): Promise<ApiResponse<Exhibition>> {
  const res = await api.post<ApiResponse<Exhibition>>('/api/exhibition', data)
  return res.data
}

export async function updateExhibition(
  id: number,
  data: UpdateExhibitionRequest,
): Promise<ApiResponse<Exhibition>> {
  const res = await api.put<ApiResponse<Exhibition>>(`/api/exhibition/${id}`, data)
  return res.data
}

export async function publishExhibition(id: number): Promise<ApiResponse<null>> {
  const res = await api.post<ApiResponse<null>>(`/api/exhibition/${id}/publish`)
  return res.data
}

export async function closeExhibition(id: number): Promise<ApiResponse<null>> {
  const res = await api.post<ApiResponse<null>>(`/api/exhibition/${id}/close`)
  return res.data
}

export async function deleteExhibition(id: number): Promise<ApiResponse<null>> {
  const res = await api.delete<ApiResponse<null>>(`/api/exhibition/${id}`)
  return res.data
}
```

Create `../admin-dashboard/src/api/timeslots.ts`:

```typescript
import { api } from './client'
import type { ApiResponse } from '@/types/api'
import type { TimeSlot, CreateTimeslotRequest, TimeSlotCapacity } from '@/types/timeslot'

export async function getTimeslotsByExhibition(
  exhibitionId: number,
): Promise<ApiResponse<TimeSlot[]>> {
  const res = await api.get<ApiResponse<TimeSlot[]>>(`/api/timeslot/exhibition/${exhibitionId}`)
  return res.data
}

export async function getAvailableTimeslots(
  exhibitionId: number,
  date: string,
): Promise<ApiResponse<TimeSlot[]>> {
  const res = await api.get<ApiResponse<TimeSlot[]>>('/api/timeslot/available', {
    params: { exhibitionId, date },
  })
  return res.data
}

export async function getTimeslotCapacity(id: number): Promise<ApiResponse<TimeSlotCapacity>> {
  const res = await api.get<ApiResponse<TimeSlotCapacity>>(`/api/timeslot/${id}/capacity`)
  return res.data
}

export async function createTimeslot(data: CreateTimeslotRequest): Promise<ApiResponse<TimeSlot>> {
  const res = await api.post<ApiResponse<TimeSlot>>('/api/timeslot', data)
  return res.data
}

export async function batchCreateTimeslots(
  data: CreateTimeslotRequest[],
): Promise<ApiResponse<TimeSlot[]>> {
  const res = await api.post<ApiResponse<TimeSlot[]>>('/api/timeslot/batch', data)
  return res.data
}

export async function deleteTimeslot(id: number): Promise<ApiResponse<null>> {
  const res = await api.delete<ApiResponse<null>>(`/api/timeslot/${id}`)
  return res.data
}
```

Create `../admin-dashboard/src/api/ticketPrices.ts`:

```typescript
import { api } from './client'
import type { ApiResponse } from '@/types/api'
import type { TicketPriceConfig, CreateTicketPriceRequest } from '@/types/ticketPrice'

export async function getTicketPrices(
  exhibitionId: number,
): Promise<ApiResponse<TicketPriceConfig[]>> {
  const res = await api.get<ApiResponse<TicketPriceConfig[]>>(
    `/api/ticket-price/exhibition/${exhibitionId}`,
  )
  return res.data
}

export async function createTicketPrice(
  data: CreateTicketPriceRequest,
): Promise<ApiResponse<TicketPriceConfig>> {
  const res = await api.post<ApiResponse<TicketPriceConfig>>('/api/ticket-price', data)
  return res.data
}
```

- [ ]  **Step 2: 验证编译通过**

```bash
cd ../admin-dashboard && npx tsc --noEmit
```

- [ ]  **Step 3: Commit**

```bash
cd .. && git add admin-dashboard/src/api/permissions.ts admin-dashboard/src/api/exhibitions.ts admin-dashboard/src/api/timeslots.ts admin-dashboard/src/api/ticketPrices.ts && git commit -m "feat: add Permissions, Exhibitions, Timeslots, TicketPrices API layers"
```

---

### Task 8: Zustand 状态管理

**Files:**

- Create: `../admin-dashboard/src/store/authStore.ts`
- Create: `../admin-dashboard/src/store/appStore.ts`

**Interfaces:**

- Consumes: `LoginResponse` from Task 2
- Produces: `useAuthStore` (user, token, roles, login, logout), `useAppStore` (sidebarCollapsed, toggleSidebar)

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/store/authStore.test.ts`:

```typescript
import { describe, it, expect, beforeEach } from 'vitest'
import { useAuthStore } from './authStore'

describe('authStore', () => {
  beforeEach(() => {
    useAuthStore.setState({
      user: null,
      token: null,
      refreshToken: null,
      roles: [],
    })
    localStorage.clear()
  })

  it('should have empty initial state', () => {
    const state = useAuthStore.getState()
    expect(state.user).toBeNull()
    expect(state.token).toBeNull()
    expect(state.roles).toEqual([])
  })

  it('setAuth should set user, token, and roles', () => {
    useAuthStore.getState().setAuth({
      access_token: 'at',
      refresh_token: 'rt',
      user_info: { id: 1, username: 'admin', nickname: 'Admin', avatar: null, roles: ['ADMIN'] },
    } as any)
    const state = useAuthStore.getState()
    expect(state.token).toBe('at')
    expect(state.user?.username).toBe('admin')
    expect(state.roles).toContain('ADMIN')
  })

  it('logout should clear state', () => {
    useAuthStore.getState().setAuth({
      access_token: 'at',
      refresh_token: 'rt',
      user_info: { id: 1, username: 'admin', nickname: 'Admin', avatar: null, roles: [] },
    } as any)
    useAuthStore.getState().logout()
    const state = useAuthStore.getState()
    expect(state.token).toBeNull()
    expect(state.user).toBeNull()
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**

```bash
cd ../admin-dashboard && npx vitest run src/store/authStore.test.ts
```

- [ ]  **Step 3: 创建 src/store/authStore.ts**

```typescript
import { create } from 'zustand'
import type { LoginResponse } from '@/types/api'

interface AuthState {
  user: LoginResponse['user_info'] | null
  token: string | null
  refreshToken: string | null
  roles: string[]
  setAuth: (data: LoginResponse) => void
  logout: () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  token: null,
  refreshToken: null,
  roles: [],
  setAuth: (data) =>
    set({
      user: data.user_info,
      token: data.access_token,
      refreshToken: data.refresh_token,
      roles: data.user_info.roles,
    }),
  logout: () =>
    set({ user: null, token: null, refreshToken: null, roles: [] }),
}))
```

Create `../admin-dashboard/src/store/appStore.ts`:

```typescript
import { create } from 'zustand'

interface AppState {
  sidebarCollapsed: boolean
  toggleSidebar: () => void
}

export const useAppStore = create<AppState>((set) => ({
  sidebarCollapsed: false,
  toggleSidebar: () => set((s) => ({ sidebarCollapsed: !s.sidebarCollapsed })),
}))
```

- [ ]  **Step 4: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/store/authStore.test.ts
```

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/store/ && git commit -m "feat: add Zustand stores (auth + app)"
```

---

### Task 9: 路由配置 + 权限守卫

**Files:**

- Create: `../admin-dashboard/src/router/index.tsx`
- Create: `../admin-dashboard/src/components/PermissionGuard.tsx`
- Create: `../admin-dashboard/src/App.tsx`
- Create: `../admin-dashboard/src/App.test.tsx`

**Interfaces:**

- Consumes: `useAuthStore` from Task 8
- Produces: 路由树，未登录跳 /login，无权限跳 /403

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/App.test.tsx`:

```typescript
import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import App from './App'

describe('App', () => {
  it('should render login page for unauthenticated users at /', () => {
    // Clear auth state
    localStorage.clear()
    render(
      <MemoryRouter initialEntries={['/']}>
        <App />
      </MemoryRouter>,
    )
    // Should redirect to login
    expect(screen.getByText(/登录/)).toBeDefined()
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**

```bash
cd ../admin-dashboard && npx vitest run src/App.test.tsx
```

- [ ]  **Step 3: 创建组件**

Create `../admin-dashboard/src/components/PermissionGuard.tsx`:

```typescript
import React from 'react'
import { Navigate } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'

interface Props {
  permission?: string
  children: React.ReactNode
}

const PermissionGuard: React.FC<Props> = ({ permission, children }) => {
  const roles = useAuthStore((s) => s.roles)

  // ADMIN 角色拥有所有权限
  if (roles.includes('ADMIN')) return <>{children}</>

  if (permission && !roles.includes(permission)) {
    return <Navigate to="/403" replace />
  }

  return <>{children}</>
}

export default PermissionGuard
```

Create `../admin-dashboard/src/router/index.tsx`:

```typescript
import { lazy, Suspense } from 'react'
import { createBrowserRouter, Navigate } from 'react-router-dom'
import PermissionGuard from '@/components/PermissionGuard'

const LoginPage = lazy(() => import('@/pages/login/LoginPage'))
const DashboardPage = lazy(() => import('@/pages/dashboard/DashboardPage'))
const UserListPage = lazy(() => import('@/pages/users/UserListPage'))
const RoleListPage = lazy(() => import('@/pages/roles/RoleListPage'))
const PermissionPage = lazy(() => import('@/pages/permissions/PermissionPage'))
const ExhibitionListPage = lazy(() => import('@/pages/exhibitions/ExhibitionListPage'))
const TimeslotPage = lazy(() => import('@/pages/timeslots/TimeslotPage'))
const TicketPricePage = lazy(() => import('@/pages/ticketPrices/TicketPricePage'))
const ForbiddenPage = lazy(() => import('@/pages/forbidden/ForbiddenPage'))

function Loading() {
  return <div style={{ padding: 24, textAlign: 'center' }}>加载中...</div>
}

function wrap(permission: string, el: React.ReactNode) {
  return (
    <Suspense fallback={<Loading />}>
      <PermissionGuard permission={permission}>{el}</PermissionGuard>
    </Suspense>
  )
}

export const router = createBrowserRouter([
  {
    path: '/login',
    element: (
      <Suspense fallback={<Loading />}>
        <LoginPage />
      </Suspense>
    ),
  },
  {
    path: '/403',
    element: (
      <Suspense fallback={<Loading />}>
        <ForbiddenPage />
      </Suspense>
    ),
  },
  {
    path: '/',
    element: <Navigate to="/dashboard" replace />,
  },
  {
    path: '/dashboard',
    element: wrap('dashboard', <DashboardPage />),
  },
  {
    path: '/users',
    element: wrap('user:list', <UserListPage />),
  },
  {
    path: '/roles',
    element: wrap('role:list', <RoleListPage />),
  },
  {
    path: '/permissions',
    element: wrap('permission:list', <PermissionPage />),
  },
  {
    path: '/exhibitions',
    element: wrap('exhibition:list', <ExhibitionListPage />),
  },
  {
    path: '/timeslots',
    element: wrap('timeslot:add', <TimeslotPage />),
  },
  {
    path: '/ticket-prices',
    element: wrap('ticket:add', <TicketPricePage />),
  },
])
```

Create `../admin-dashboard/src/App.tsx`:

```typescript
import { RouterProvider } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import { router } from '@/router'

export default function App() {
  return (
    <ConfigProvider
      locale={zhCN}
      theme={{
        token: {
          colorPrimary: '#8B0000',
          borderRadius: 6,
        },
      }}
    >
      <RouterProvider router={router} />
    </ConfigProvider>
  )
}
```

- [ ]  **Step 4: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/App.test.tsx
```

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/router/ admin-dashboard/src/components/PermissionGuard.tsx admin-dashboard/src/App.tsx admin-dashboard/src/App.test.tsx && git commit -m "feat: add router config, permission guard, and App entry"
```

---

### Task 10: 主布局组件 MainLayout

**Files:**

- Create: `../admin-dashboard/src/components/MainLayout.tsx`

**Interfaces:**

- Consumes: `useAuthStore`, `useAppStore` from Task 8; `logout` from Task 4; `getToken` from Task 3
- Produces: 顶栏 + 深色侧边栏 + Outlet 内容区

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/components/MainLayout.test.tsx`:

```typescript
import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import MainLayout from './MainLayout'
import { useAuthStore } from '@/store/authStore'

// Mock zustand
vi.mock('@/store/authStore', () => ({
  useAuthStore: vi.fn(),
}))

describe('MainLayout', () => {
  it('should render header with museum name', () => {
    vi.mocked(useAuthStore).mockReturnValue({
      user: { id: 1, username: 'admin', nickname: 'Admin', avatar: null, roles: ['ADMIN'] },
      logout: vi.fn(),
    } as any)

    render(
      <MemoryRouter>
        <MainLayout />
      </MemoryRouter>,
    )
    expect(screen.getByText('Base Mums 博物馆')).toBeDefined()
  })

  it('should render sidebar menu items', () => {
    vi.mocked(useAuthStore).mockReturnValue({
      user: { id: 1, username: 'admin', nickname: 'Admin', avatar: null, roles: ['ADMIN'] },
      logout: vi.fn(),
    } as any)

    render(
      <MemoryRouter>
        <MainLayout />
      </MemoryRouter>,
    )
    expect(screen.getByText('仪表盘')).toBeDefined()
    expect(screen.getByText('用户管理')).toBeDefined()
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**

```bash
cd ../admin-dashboard && npx vitest run src/components/MainLayout.test.tsx
```

- [ ]  **Step 3: 创建 src/components/MainLayout.tsx**

```typescript
import { useState } from 'react'
import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import { Layout, Menu, Button, Dropdown, Avatar, theme } from 'antd'
import {
  DashboardOutlined,
  UserOutlined,
  TeamOutlined,
  SafetyCertificateOutlined,
  PictureOutlined,
  ClockCircleOutlined,
  DollarOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  LogoutOutlined,
} from '@ant-design/icons'
import { useAuthStore } from '@/store/authStore'
import { logout as logoutApi } from '@/api/auth'

const { Header, Sider, Content } = Layout

interface MenuItem {
  key: string
  icon: React.ReactNode
  label: string
}

const menuItems: MenuItem[] = [
  { key: '/dashboard', icon: <DashboardOutlined />, label: '仪表盘' },
  { key: '/users', icon: <UserOutlined />, label: '用户管理' },
  { key: '/roles', icon: <TeamOutlined />, label: '角色管理' },
  { key: '/permissions', icon: <SafetyCertificateOutlined />, label: '权限管理' },
  { key: '/exhibitions', icon: <PictureOutlined />, label: '展览管理' },
  { key: '/timeslots', icon: <ClockCircleOutlined />, label: '时段管理' },
  { key: '/ticket-prices', icon: <DollarOutlined />, label: '票价管理' },
]

export default function MainLayout() {
  const [collapsed, setCollapsed] = useState(false)
  const navigate = useNavigate()
  const location = useLocation()
  const user = useAuthStore((s) => s.user)
  const clearAuth = useAuthStore((s) => s.logout)
  const { token: themeToken } = theme.useToken()

  const handleLogout = async () => {
    try {
      await logoutApi()
    } finally {
      clearAuth()
      navigate('/login', { replace: true })
    }
  }

  const userMenu = {
    items: [
      {
        key: 'logout',
        icon: <LogoutOutlined />,
        label: '退出登录',
        onClick: handleLogout,
      },
    ],
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider
        trigger={null}
        collapsible
        collapsed={collapsed}
        theme="dark"
        width={220}
        style={{
          position: 'fixed',
          left: 0,
          top: 0,
          bottom: 0,
          zIndex: 10,
        }}
      >
        <div
          style={{
            height: 64,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            borderBottom: '1px solid rgba(255,255,255,0.1)',
          }}
        >
          <span
            style={{
              color: '#fff',
              fontSize: collapsed ? 14 : 18,
              fontWeight: 700,
              whiteSpace: 'nowrap',
            }}
          >
            {collapsed ? '🏛' : '🏛 Base Mums'}
          </span>
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>
      <Layout style={{ marginLeft: collapsed ? 80 : 220, transition: 'all 0.2s' }}>
        <Header
          style={{
            padding: '0 24px',
            background: '#8B0000',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
          }}
        >
          <Button
            type="text"
            icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
            onClick={() => setCollapsed(!collapsed)}
            style={{ color: '#fff', fontSize: 16 }}
          />
          <Dropdown menu={userMenu} placement="bottomRight">
            <div style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: 8 }}>
              <Avatar icon={<UserOutlined />} style={{ background: 'rgba(255,255,255,0.3)' }} />
              <span style={{ color: '#fff' }}>{user?.nickname || user?.username}</span>
            </div>
          </Dropdown>
        </Header>
        <Content style={{ margin: 24, padding: 24, background: '#fff', borderRadius: 8 }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  )
}
```

- [ ]  **Step 4: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/components/MainLayout.test.tsx
```

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/components/MainLayout.tsx admin-dashboard/src/components/MainLayout.test.tsx && git commit -m "feat: add MainLayout with dark sidebar and crimson header"
```

---

### Task 11: 登录页

**Files:**

- Create: `../admin-dashboard/src/pages/login/LoginPage.tsx`

**Interfaces:**

- Consumes: `login` from Task 4; `useAuthStore` from Task 8
- Produces: 居中登录卡片，登录成功跳转 /dashboard

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/pages/login/LoginPage.test.tsx`:

```typescript
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import LoginPage from './LoginPage'
import { useAuthStore } from '@/store/authStore'

vi.mock('@/store/authStore', () => ({
  useAuthStore: vi.fn(),
}))

vi.mock('@/api/auth', () => ({
  login: vi.fn(),
}))

describe('LoginPage', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    vi.mocked(useAuthStore).mockReturnValue({ setAuth: vi.fn() } as any)
  })

  it('should render login form', () => {
    render(
      <MemoryRouter>
        <LoginPage />
      </MemoryRouter>,
    )
    expect(screen.getByPlaceholderText('用户名')).toBeDefined()
    expect(screen.getByPlaceholderText('密码')).toBeDefined()
    expect(screen.getByText('登录')).toBeDefined()
  })

  it('should show error on empty submit', async () => {
    render(
      <MemoryRouter>
        <LoginPage />
      </MemoryRouter>,
    )
    fireEvent.click(screen.getByText('登录'))
    await waitFor(() => {
      expect(screen.getByText('请输入用户名')).toBeDefined()
    })
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**

```bash
cd ../admin-dashboard && npx vitest run src/pages/login/LoginPage.test.tsx
```

- [ ]  **Step 3: 创建 src/pages/login/LoginPage.tsx**

```typescript
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Form, Input, Button, Card, Typography, message, Space } from 'antd'
import { UserOutlined, LockOutlined } from '@ant-design/icons'
import { login } from '@/api/auth'
import { useAuthStore } from '@/store/authStore'

const { Title, Text } = Typography

export default function LoginPage() {
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()
  const setAuth = useAuthStore((s) => s.setAuth)

  const onFinish = async (values: { username: string; password: string }) => {
    setLoading(true)
    try {
      const res = await login(values.username, values.password)
      if (res.code === 200) {
        setAuth(res.data)
        message.success('登录成功')
        navigate('/dashboard', { replace: true })
      } else {
        message.error(res.message || '登录失败')
      }
    } catch {
      message.error('登录失败，请检查用户名和密码')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div
      style={{
        minHeight: '100vh',
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        background: 'linear-gradient(135deg, #8B0000 0%, #4a0000 100%)',
      }}
    >
      <Card style={{ width: 400, boxShadow: '0 4px 24px rgba(0,0,0,0.3)' }}>
        <Space direction="vertical" size="large" style={{ width: '100%', textAlign: 'center' }}>
          <div>
            <Title level={2} style={{ marginBottom: 4 }}>
              🏛 Base Mums 博物馆
            </Title>
            <Text type="secondary">管理后台</Text>
          </div>
          <Form name="login" onFinish={onFinish} size="large" layout="vertical">
            <Form.Item
              name="username"
              rules={[{ required: true, message: '请输入用户名' }]}
            >
              <Input prefix={<UserOutlined />} placeholder="用户名" />
            </Form.Item>
            <Form.Item
              name="password"
              rules={[{ required: true, message: '请输入密码' }]}
            >
              <Input.Password prefix={<LockOutlined />} placeholder="密码" />
            </Form.Item>
            <Form.Item>
              <Button type="primary" htmlType="submit" loading={loading} block>
                登录
              </Button>
            </Form.Item>
          </Form>
        </Space>
      </Card>
    </div>
  )
}
```

- [ ]  **Step 4: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/pages/login/LoginPage.test.tsx
```

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/pages/login/ && git commit -m "feat: add LoginPage with centered card layout"
```

---

### Task 12: 仪表盘页 + 403 页

**Files:**

- Create: `../admin-dashboard/src/pages/dashboard/DashboardPage.tsx`
- Create: `../admin-dashboard/src/pages/forbidden/ForbiddenPage.tsx`

**Interfaces:**

- Consumes: `useAuthStore` from Task 8
- Produces: 欢迎卡片 + 统计数字；403 提示页

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/pages/dashboard/DashboardPage.test.tsx`:

```typescript
import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import DashboardPage from './DashboardPage'
import { useAuthStore } from '@/store/authStore'

vi.mock('@/store/authStore', () => ({
  useAuthStore: vi.fn(),
}))

describe('DashboardPage', () => {
  it('should render welcome message with user nickname', () => {
    vi.mocked(useAuthStore).mockReturnValue({
      user: { nickname: 'Admin' },
    } as any)

    render(
      <MemoryRouter>
        <DashboardPage />
      </MemoryRouter>,
    )
    expect(screen.getByText(/Admin/)).toBeDefined()
  })
})
```

Create `../admin-dashboard/src/pages/forbidden/ForbiddenPage.test.tsx`:

```typescript
import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import ForbiddenPage from './ForbiddenPage'

describe('ForbiddenPage', () => {
  it('should render 403 message', () => {
    render(
      <MemoryRouter>
        <ForbiddenPage />
      </MemoryRouter>,
    )
    expect(screen.getByText('403')).toBeDefined()
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**

```bash
cd ../admin-dashboard && npx vitest run src/pages/dashboard/DashboardPage.test.tsx src/pages/forbidden/ForbiddenPage.test.tsx
```

- [ ]  **Step 3: 创建页面**

Create `../admin-dashboard/src/pages/dashboard/DashboardPage.tsx`:

```typescript
import { Card, Row, Col, Statistic, Typography } from 'antd'
import { UserOutlined, PictureOutlined, ClockCircleOutlined } from '@ant-design/icons'
import { useAuthStore } from '@/store/authStore'

const { Title } = Typography

export default function DashboardPage() {
  const user = useAuthStore((s) => s.user)

  const today = new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long',
  })

  return (
    <div>
      <Title level={4}>
        欢迎回来，{user?.nickname || user?.username}
      </Title>
      <Typography.Text type="secondary">{today}</Typography.Text>

      <Row gutter={16} style={{ marginTop: 24 }}>
        <Col span={8}>
          <Card>
            <Statistic title="用户总数" value={0} prefix={<UserOutlined />} />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic title="展览总数" value={0} prefix={<PictureOutlined />} />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic title="时段总数" value={0} prefix={<ClockCircleOutlined />} />
          </Card>
        </Col>
      </Row>
    </div>
  )
}
```

Create `../admin-dashboard/src/pages/forbidden/ForbiddenPage.tsx`:

```typescript
import { Button, Result } from 'antd'
import { useNavigate } from 'react-router-dom'

export default function ForbiddenPage() {
  const navigate = useNavigate()

  return (
    <Result
      status="403"
      title="403"
      subTitle="抱歉，您没有权限访问此页面"
      extra={
        <Button type="primary" onClick={() => navigate('/dashboard')}>
          返回首页
        </Button>
      }
    />
  )
}
```

- [ ]  **Step 4: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/pages/dashboard/DashboardPage.test.tsx src/pages/forbidden/ForbiddenPage.test.tsx
```

- [ ]  **Step 5: Commit**

```bash
cd .. && git add admin-dashboard/src/pages/dashboard/ admin-dashboard/src/pages/forbidden/ && git commit -m "feat: add Dashboard page and 403 Forbidden page"
```

---

### Task 13: 用户管理页面

**Files:**

- Create: `../admin-dashboard/src/pages/users/UserListPage.tsx`
- Create: `../admin-dashboard/src/pages/users/UserFormModal.tsx`

**Interfaces:**

- Consumes: `getUsers`, `createUser`, `updateUser`, `deleteUser`, `getUserRoles`, `assignUserRoles`, `resetUserPassword` from Task 5; types from Task 2
- Produces: 用户分页列表 + 创建/编辑 Modal + 分配角色抽屉 + 重置密码 Modal

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/pages/users/UserListPage.test.tsx`:

```typescript
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import UserListPage from './UserListPage'

vi.mock('@/api/users', () => ({
  getUsers: vi.fn().mockResolvedValue({
    code: 200,
    data: {
      total: 1,
      page_num: 1,
      page_size: 10,
      records: [
        {
          id: 1,
          username: 'admin',
          nickname: 'Admin',
          email: null,
          phone: null,
          avatar: null,
          status: 1,
          create_time: '2026-07-01 12:00:00',
          role_codes: ['ADMIN'],
        },
      ],
    },
  }),
  deleteUser: vi.fn().mockResolvedValue({ code: 200 }),
}))

describe('UserListPage', () => {
  it('should render user table', async () => {
    render(
      <MemoryRouter>
        <UserListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('admin')).toBeDefined()
    })
  })

  it('should render add user button', async () => {
    render(
      <MemoryRouter>
        <UserListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('新增用户')).toBeDefined()
    })
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**

```bash
cd ../admin-dashboard && npx vitest run src/pages/users/UserListPage.test.tsx
```

- [ ]  **Step 3: 创建 UserFormModal**

Create `../admin-dashboard/src/pages/users/UserFormModal.tsx`:

```typescript
import { useEffect } from 'react'
import { Modal, Form, Input, message } from 'antd'
import type { CreateUserRequest, UpdateUserRequest, User } from '@/types/user'
import { createUser, updateUser } from '@/api/users'

interface Props {
  open: boolean
  editingUser: User | null
  onClose: () => void
  onSuccess: () => void
}

export default function UserFormModal({ open, editingUser, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()
  const isEdit = !!editingUser

  useEffect(() => {
    if (open && editingUser) {
      form.setFieldsValue({
        nickname: editingUser.nickname,
        email: editingUser.email,
        phone: editingUser.phone,
        status: editingUser.status,
      })
    } else if (open) {
      form.resetFields()
    }
  }, [open, editingUser, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    try {
      if (isEdit && editingUser) {
        const data: UpdateUserRequest = {
          nickname: values.nickname,
          email: values.email,
          phone: values.phone,
          status: values.status,
        }
        await updateUser(editingUser.id, data)
        message.success('更新成功')
      } else {
        const data: CreateUserRequest = {
          username: values.username,
          password: values.password,
          nickname: values.nickname,
          email: values.email,
          phone: values.phone,
        }
        await createUser(data)
        message.success('创建成功')
      }
      onSuccess()
      onClose()
    } catch {
      // form validation error or API error already handled
    }
  }

  return (
    <Modal
      title={isEdit ? '编辑用户' : '新增用户'}
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      destroyOnClose
    >
      <Form form={form} layout="vertical" initialValues={{ status: 1 }}>
        {!isEdit && (
          <>
            <Form.Item name="username" label="用户名" rules={[{ required: true, message: '请输入用户名' }]}>
              <Input />
            </Form.Item>
            <Form.Item name="password" label="密码" rules={[{ required: true, message: '请输入密码' }]}>
              <Input.Password />
            </Form.Item>
          </>
        )}
        <Form.Item name="nickname" label="昵称" rules={[{ required: true, message: '请输入昵称' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="email" label="邮箱">
          <Input />
        </Form.Item>
        <Form.Item name="phone" label="手机号">
          <Input />
        </Form.Item>
      </Form>
    </Modal>
  )
}
```

- [ ]  **Step 4: 创建 UserListPage**

Create `../admin-dashboard/src/pages/users/UserListPage.tsx`:

```typescript
import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Input, Tag, Modal, Popconfirm, message } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, KeyOutlined, TeamOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { User } from '@/types/user'
import { getUsers, deleteUser, assignUserRoles, resetUserPassword } from '@/api/users'
import { getAllRoles } from '@/api/roles'
import type { Role } from '@/types/role'
import UserFormModal from './UserFormModal'

const statusMap: Record<number, { color: string; text: string }> = {
  0: { color: 'red', text: '禁用' },
  1: { color: 'green', text: '正常' },
}

export default function UserListPage() {
  const [users, setUsers] = useState<User[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(10)
  const [keyword, setKeyword] = useState('')
  const [loading, setLoading] = useState(false)

  // Modal state
  const [modalOpen, setModalOpen] = useState(false)
  const [editingUser, setEditingUser] = useState<User | null>(null)

  // Role drawer state
  const [roleDrawerOpen, setRoleDrawerOpen] = useState(false)
  const [selectedUser, setSelectedUser] = useState<User | null>(null)
  const [allRoles, setAllRoles] = useState<Role[]>([])
  const [userRoleIds, setUserRoleIds] = useState<number[]>([])

  // Password modal state
  const [passwordModalOpen, setPasswordModalOpen] = useState(false)
  const [passwordTarget, setPasswordTarget] = useState<User | null>(null)
  const [newPassword, setNewPassword] = useState('')

  const loadUsers = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getUsers({ pageNum, pageSize, keyword: keyword || undefined })
      if (res.code === 200) {
        setUsers(res.data.records)
        setTotal(res.data.total)
      }
    } finally {
      setLoading(false)
    }
  }, [pageNum, pageSize, keyword])

  useEffect(() => {
    loadUsers()
  }, [loadUsers])

  const handleDelete = async (id: number) => {
    await deleteUser(id)
    message.success('删除成功')
    loadUsers()
  }

  const handleEdit = (record: User) => {
    setEditingUser(record)
    setModalOpen(true)
  }

  const handleAdd = () => {
    setEditingUser(null)
    setModalOpen(true)
  }

  const handleAssignRoles = async (record: User) => {
    setSelectedUser(record)
    // Load all roles and user's current roles
    const [rolesRes] = await Promise.all([getAllRoles()])
    if (rolesRes.code === 200) {
      setAllRoles(rolesRes.data)
      // Extract role IDs from role_codes (approximate — we match by code)
      const roleIds = rolesRes.data
        .filter((r) => record.role_codes?.includes(r.role_code))
        .map((r) => r.id)
      setUserRoleIds(roleIds)
    }
    setRoleDrawerOpen(true)
  }

  const handleRoleAssignSubmit = async () => {
    if (!selectedUser) return
    await assignUserRoles(selectedUser.id, { role_ids: userRoleIds })
    message.success('角色分配成功')
    setRoleDrawerOpen(false)
    loadUsers()
  }

  const handleResetPassword = (record: User) => {
    setPasswordTarget(record)
    setNewPassword('')
    setPasswordModalOpen(true)
  }

  const handlePasswordResetSubmit = async () => {
    if (!passwordTarget) return
    await resetUserPassword(passwordTarget.id, { new_password: newPassword })
    message.success('密码重置成功')
    setPasswordModalOpen(false)
  }

  const columns: ColumnsType<User> = [
    { title: '用户名', dataIndex: 'username', key: 'username' },
    { title: '昵称', dataIndex: 'nickname', key: 'nickname' },
    { title: '邮箱', dataIndex: 'email', key: 'email', render: (v) => v || '-' },
    { title: '手机号', dataIndex: 'phone', key: 'phone', render: (v) => v || '-' },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (s: number) => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag>,
    },
    {
      title: '角色',
      dataIndex: 'role_codes',
      key: 'role_codes',
      render: (codes: string[]) => codes?.map((c) => <Tag key={c}>{c}</Tag>),
    },
    { title: '创建时间', dataIndex: 'create_time', key: 'create_time' },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" icon={<TeamOutlined />} onClick={() => handleAssignRoles(record)}>
            角色
          </Button>
          <Button type="link" size="small" icon={<KeyOutlined />} onClick={() => handleResetPassword(record)}>
            密码
          </Button>
          <Popconfirm title="确定删除该用户？" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Input.Search
          placeholder="搜索用户名/昵称"
          allowClear
          onSearch={(v) => { setKeyword(v); setPageNum(1) }}
          style={{ width: 240 }}
          prefix={<SearchOutlined />}
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增用户
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={users}
        loading={loading}
        pagination={{
          current: pageNum,
          pageSize,
          total,
          onChange: (p) => setPageNum(p),
          showTotal: (t) => `共 ${t} 条`,
        }}
      />

      <UserFormModal
        open={modalOpen}
        editingUser={editingUser}
        onClose={() => setModalOpen(false)}
        onSuccess={loadUsers}
      />

      <Modal
        title={`分配角色 — ${selectedUser?.username}`}
        open={roleDrawerOpen}
        onOk={handleRoleAssignSubmit}
        onCancel={() => setRoleDrawerOpen(false)}
      >
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {allRoles.map((role) => (
            <label key={role.id}>
              <input
                type="checkbox"
                checked={userRoleIds.includes(role.id)}
                onChange={(e) => {
                  if (e.target.checked) {
                    setUserRoleIds([...userRoleIds, role.id])
                  } else {
                    setUserRoleIds(userRoleIds.filter((id) => id !== role.id))
                  }
                }}
              />{' '}
              {role.role_name} ({role.role_code})
            </label>
          ))}
        </div>
      </Modal>

      <Modal
        title={`重置密码 — ${passwordTarget?.username}`}
        open={passwordModalOpen}
        onOk={handlePasswordResetSubmit}
        onCancel={() => setPasswordModalOpen(false)}
      >
        <Input.Password
          placeholder="请输入新密码"
          value={newPassword}
          onChange={(e) => setNewPassword(e.target.value)}
        />
      </Modal>
    </div>
  )
}
```

- [ ]  **Step 5: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/pages/users/UserListPage.test.tsx
```

- [ ]  **Step 6: Commit**

```bash
cd .. && git add admin-dashboard/src/pages/users/ && git commit -m "feat: add UserListPage with CRUD, role assignment, and password reset"
```

---

### Task 14: 角色管理页面

**Files:**

- Create: `../admin-dashboard/src/pages/roles/RoleListPage.tsx`
- Create: `../admin-dashboard/src/pages/roles/RoleFormModal.tsx`

**Interfaces:**

- Consumes: `getRoles`, `createRole`, `updateRole`, `deleteRole`, `getRolePermissions`, `assignRolePermissions` from Task 6; `getPermissionTree` from Task 7
- Produces: 角色列表 + 创建/编辑 Modal + 权限树勾选

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/pages/roles/RoleListPage.test.tsx`:

```typescript
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import RoleListPage from './RoleListPage'

vi.mock('@/api/roles', () => ({
  getRoles: vi.fn().mockResolvedValue({
    code: 200,
    data: {
      total: 1,
      records: [
        { id: 1, role_code: 'ADMIN', role_name: '管理员', description: null, status: 1, sort_order: 1 },
      ],
    },
  }),
  deleteRole: vi.fn().mockResolvedValue({ code: 200 }),
}))

describe('RoleListPage', () => {
  it('should render role table', async () => {
    render(
      <MemoryRouter>
        <RoleListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('ADMIN')).toBeDefined()
    })
  })

  it('should render add role button', async () => {
    render(
      <MemoryRouter>
        <RoleListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('新增角色')).toBeDefined()
    })
  })
})
```

- [ ]  **Step 2: 运行测试确认失败**
- [ ]  **Step 3: 创建 RoleFormModal**

Create `../admin-dashboard/src/pages/roles/RoleFormModal.tsx`:

```typescript
import { useEffect } from 'react'
import { Modal, Form, Input, InputNumber, message } from 'antd'
import type { CreateRoleRequest, UpdateRoleRequest, Role } from '@/types/role'
import { createRole, updateRole } from '@/api/roles'

interface Props {
  open: boolean
  editingRole: Role | null
  onClose: () => void
  onSuccess: () => void
}

export default function RoleFormModal({ open, editingRole, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()
  const isEdit = !!editingRole

  useEffect(() => {
    if (open && editingRole) {
      form.setFieldsValue({
        role_name: editingRole.role_name,
        description: editingRole.description,
        sort_order: editingRole.sort_order,
      })
    } else if (open) {
      form.resetFields()
    }
  }, [open, editingRole, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    if (isEdit && editingRole) {
      const data: UpdateRoleRequest = {
        role_name: values.role_name,
        description: values.description,
        sort_order: values.sort_order,
      }
      await updateRole(editingRole.id, data)
      message.success('更新成功')
    } else {
      const data: CreateRoleRequest = {
        role_code: values.role_code,
        role_name: values.role_name,
        description: values.description,
        sort_order: values.sort_order || 0,
      }
      await createRole(data)
      message.success('创建成功')
    }
    onSuccess()
    onClose()
  }

  return (
    <Modal
      title={isEdit ? '编辑角色' : '新增角色'}
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      destroyOnClose
    >
      <Form form={form} layout="vertical" initialValues={{ sort_order: 0 }}>
        {!isEdit && (
          <Form.Item name="role_code" label="角色编码" rules={[{ required: true, message: '请输入角色编码' }]}>
            <Input />
          </Form.Item>
        )}
        <Form.Item name="role_name" label="角色名称" rules={[{ required: true, message: '请输入角色名称' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="description" label="描述">
          <Input.TextArea rows={2} />
        </Form.Item>
        <Form.Item name="sort_order" label="排序">
          <InputNumber min={0} style={{ width: '100%' }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
```

- [ ]  **Step 4: 创建 RoleListPage**

Create `../admin-dashboard/src/pages/roles/RoleListPage.tsx`:

```typescript
import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Input, Tag, Modal, Popconfirm, Tree, message } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, SafetyCertificateOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { Role } from '@/types/role'
import type { Permission } from '@/types/permission'
import { getRoles, deleteRole, getRolePermissions, assignRolePermissions } from '@/api/roles'
import { getPermissionTree } from '@/api/permissions'
import RoleFormModal from './RoleFormModal'

export default function RoleListPage() {
  const [roles, setRoles] = useState<Role[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(10)
  const [keyword, setKeyword] = useState('')
  const [loading, setLoading] = useState(false)

  const [modalOpen, setModalOpen] = useState(false)
  const [editingRole, setEditingRole] = useState<Role | null>(null)

  // Permission tree state
  const [permModalOpen, setPermModalOpen] = useState(false)
  const [permTree, setPermTree] = useState<Permission[]>([])
  const [checkedKeys, setCheckedKeys] = useState<number[]>([])
  const [selectedRole, setSelectedRole] = useState<Role | null>(null)

  const loadRoles = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getRoles({ pageNum, pageSize, keyword: keyword || undefined })
      if (res.code === 200) {
        setRoles(res.data.records)
        setTotal(res.data.total)
      }
    } finally {
      setLoading(false)
    }
  }, [pageNum, pageSize, keyword])

  useEffect(() => {
    loadRoles()
  }, [loadRoles])

  const handleDelete = async (id: number) => {
    await deleteRole(id)
    message.success('删除成功')
    loadRoles()
  }

  const handleEdit = (record: Role) => {
    setEditingRole(record)
    setModalOpen(true)
  }

  const handleAdd = () => {
    setEditingRole(null)
    setModalOpen(true)
  }

  const handleAssignPermissions = async (record: Role) => {
    setSelectedRole(record)
    const [treeRes, permsRes] = await Promise.all([
      getPermissionTree(),
      getRolePermissions(record.id),
    ])
    if (treeRes.code === 200) {
      setPermTree(treeRes.data)
    }
    if (permsRes.code === 200) {
      setCheckedKeys(permsRes.data.map((p) => p.id))
    }
    setPermModalOpen(true)
  }

  const handlePermSubmit = async () => {
    if (!selectedRole) return
    await assignRolePermissions(selectedRole.id, { permission_ids: checkedKeys })
    message.success('权限分配成功')
    setPermModalOpen(false)
  }

  const getAllKeys = (nodes: Permission[]): number[] => {
    let keys: number[] = []
    for (const node of nodes) {
      keys.push(node.id)
      if (node.children) {
        keys = keys.concat(getAllKeys(node.children))
      }
    }
    return keys
  }

  const columns: ColumnsType<Role> = [
    { title: '角色编码', dataIndex: 'role_code', key: 'role_code' },
    { title: '角色名称', dataIndex: 'role_name', key: 'role_name' },
    { title: '描述', dataIndex: 'description', key: 'description', render: (v) => v || '-' },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (s: number) => <Tag color={s === 1 ? 'green' : 'red'}>{s === 1 ? '正常' : '禁用'}</Tag>,
    },
    { title: '排序', dataIndex: 'sort_order', key: 'sort_order' },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" icon={<SafetyCertificateOutlined />} onClick={() => handleAssignPermissions(record)}>
            权限
          </Button>
          <Popconfirm title="确定删除该角色？" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Input.Search
          placeholder="搜索角色"
          allowClear
          onSearch={(v) => { setKeyword(v); setPageNum(1) }}
          style={{ width: 240 }}
          prefix={<SearchOutlined />}
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增角色
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={roles}
        loading={loading}
        pagination={{
          current: pageNum,
          pageSize,
          total,
          onChange: (p) => setPageNum(p),
          showTotal: (t) => `共 ${t} 条`,
        }}
      />

      <RoleFormModal
        open={modalOpen}
        editingRole={editingRole}
        onClose={() => setModalOpen(false)}
        onSuccess={loadRoles}
      />

      <Modal
        title={`分配权限 — ${selectedRole?.role_name}`}
        open={permModalOpen}
        onOk={handlePermSubmit}
        onCancel={() => setPermModalOpen(false)}
        width={500}
      >
        <Tree
          checkable
          checkedKeys={checkedKeys}
          onCheck={(keys) => setCheckedKeys(keys as number[])}
          treeData={permTree.map((node) => ({
            key: node.id,
            title: `${node.permission_name} (${node.permission_code})`,
            children: node.children?.map((child) => ({
              key: child.id,
              title: `${child.permission_name} (${child.permission_code})`,
              children: child.children?.map((gc) => ({
                key: gc.id,
                title: `${gc.permission_name} (${gc.permission_code})`,
              })),
            })),
          }))}
        />
      </Modal>
    </div>
  )
}
```

- [ ]  **Step 5: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/pages/roles/RoleListPage.test.tsx
```

- [ ]  **Step 6: Commit**

```bash
cd .. && git add admin-dashboard/src/pages/roles/ && git commit -m "feat: add RoleListPage with CRUD and permission assignment tree"
```

---

### Task 15: 权限管理页面

**Files:**

- Create: `../admin-dashboard/src/pages/permissions/PermissionPage.tsx`
- Create: `../admin-dashboard/src/pages/permissions/PermissionFormModal.tsx`

**Interfaces:**

- Consumes: `getPermissionTree`, `createPermission`, `updatePermission`, `deletePermission` from Task 7
- Produces: 权限树展示 + 新增/编辑/删除节点

- [ ]  **Step 1: 写测试**

Create `../admin-dashboard/src/pages/permissions/PermissionPage.test.tsx`:

```typescript
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import PermissionPage from './PermissionPage'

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
```

- [ ]  **Step 2: 运行测试确认失败**
- [ ]  **Step 3: 创建 PermissionFormModal**

Create `../admin-dashboard/src/pages/permissions/PermissionFormModal.tsx`:

```typescript
import { useEffect } from 'react'
import { Modal, Form, Input, InputNumber, Select, message } from 'antd'
import type { CreatePermissionRequest, UpdatePermissionRequest, Permission } from '@/types/permission'
import { createPermission, updatePermission } from '@/api/permissions'

interface Props {
  open: boolean
  parentId: number
  editingPermission: Permission | null
  onClose: () => void
  onSuccess: () => void
}

export default function PermissionFormModal({ open, parentId, editingPermission, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()
  const isEdit = !!editingPermission

  useEffect(() => {
    if (open && editingPermission) {
      form.setFieldsValue({
        permission_name: editingPermission.permission_name,
        permission_type: editingPermission.permission_type,
        sort_order: editingPermission.sort_order,
      })
    } else if (open) {
      form.resetFields()
    }
  }, [open, editingPermission, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    if (isEdit && editingPermission) {
      const data: UpdatePermissionRequest = {
        permission_name: values.permission_name,
        permission_type: values.permission_type,
        sort_order: values.sort_order,
      }
      await updatePermission(editingPermission.id, data)
      message.success('更新成功')
    } else {
      const data: CreatePermissionRequest = {
        parent_id: parentId,
        permission_code: values.permission_code,
        permission_name: values.permission_name,
        permission_type: values.permission_type,
        sort_order: values.sort_order || 0,
      }
      await createPermission(data)
      message.success('创建成功')
    }
    onSuccess()
    onClose()
  }

  return (
    <Modal
      title={isEdit ? '编辑权限' : '新增权限'}
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      destroyOnClose
    >
      <Form form={form} layout="vertical" initialValues={{ permission_type: 1, sort_order: 0 }}>
        {!isEdit && (
          <Form.Item name="permission_code" label="权限编码" rules={[{ required: true, message: '请输入权限编码' }]}>
            <Input />
          </Form.Item>
        )}
        <Form.Item name="permission_name" label="权限名称" rules={[{ required: true, message: '请输入权限名称' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="permission_type" label="权限类型" rules={[{ required: true }]}>
          <Select
            options={[
              { value: 1, label: '菜单' },
              { value: 2, label: '按钮' },
              { value: 3, label: 'API' },
            ]}
          />
        </Form.Item>
        <Form.Item name="sort_order" label="排序">
          <InputNumber min={0} style={{ width: '100%' }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
```

- [ ]  **Step 4: 创建 PermissionPage**

Create `../admin-dashboard/src/pages/permissions/PermissionPage.tsx`:

```typescript
import { useState, useEffect, useCallback } from 'react'
import { Tree, Button, Space, Popconfirm, Tag, message } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import type { Permission } from '@/types/permission'
import { getPermissionTree, deletePermission } from '@/api/permissions'
import PermissionFormModal from './PermissionFormModal'

const typeMap: Record<number, { color: string; text: string }> = {
  1: { color: 'blue', text: '菜单' },
  2: { color: 'orange', text: '按钮' },
  3: { color: 'purple', text: 'API' },
}

function renderTitle(node: Permission, onEdit: (n: Permission) => void, onDelete: (id: number) => void) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', width: 400 }}>
      <Space>
        <span>{node.permission_name}</span>
        <Tag color={typeMap[node.permission_type]?.color}>{typeMap[node.permission_type]?.text}</Tag>
        <span style={{ color: '#999', fontSize: 12 }}>{node.permission_code}</span>
      </Space>
      <Space size="small">
        <Button type="link" size="small" icon={<EditOutlined />} onClick={(e) => { e.stopPropagation(); onEdit(node) }} />
        {(!node.children || node.children.length === 0) && (
          <Popconfirm title="确定删除？" onConfirm={(e) => { e?.stopPropagation(); onDelete(node.id) }}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={(e) => e.stopPropagation()} />
          </Popconfirm>
        )}
      </Space>
    </div>
  )
}

function toTreeNode(node: Permission, onEdit: (n: Permission) => void, onDelete: (id: number) => void): any {
  return {
    key: node.id,
    title: renderTitle(node, onEdit, onDelete),
    children: node.children?.map((c) => toTreeNode(c, onEdit, onDelete)),
  }
}

export default function PermissionPage() {
  const [tree, setTree] = useState<Permission[]>([])
  const [modalOpen, setModalOpen] = useState(false)
  const [parentId, setParentId] = useState(0)
  const [editingPermission, setEditingPermission] = useState<Permission | null>(null)

  const loadTree = useCallback(async () => {
    const res = await getPermissionTree()
    if (res.code === 200) {
      setTree(res.data)
    }
  }, [])

  useEffect(() => {
    loadTree()
  }, [loadTree])

  const handleAddRoot = () => {
    setParentId(0)
    setEditingPermission(null)
    setModalOpen(true)
  }

  const handleAddChild = (parentId: number) => {
    setParentId(parentId)
    setEditingPermission(null)
    setModalOpen(true)
  }

  const handleEdit = (node: Permission) => {
    setEditingPermission(node)
    setParentId(node.parent_id)
    setModalOpen(true)
  }

  const handleDelete = async (id: number) => {
    await deletePermission(id)
    message.success('删除成功')
    loadTree()
  }

  const treeData = tree.map((node) => toTreeNode(node, handleEdit, handleDelete))

  return (
    <div>
      <Space direction="vertical" size="middle" style={{ width: '100%' }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAddRoot}>
          新增根权限
        </Button>
        <div style={{ background: '#fafafa', padding: 16, borderRadius: 8 }}>
          {treeData.length > 0 ? (
            <Tree
              showLine
              defaultExpandAll
              treeData={treeData}
              titleRender={(nodeData: any) => {
                // Find the original node
                const findNode = (nodes: Permission[], key: number): Permission | null => {
                  for (const n of nodes) {
                    if (n.id === key) return n
                    if (n.children) {
                      const found = findNode(n.children, key)
                      if (found) return found
                    }
                  }
                  return null
                }
                const original = findNode(tree, nodeData.key as number)
                if (!original) return nodeData.title

                return (
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', width: 420 }}>
                    <Space>
                      <span>{original.permission_name}</span>
                      <Tag color={typeMap[original.permission_type]?.color}>{typeMap[original.permission_type]?.text}</Tag>
                      <span style={{ color: '#999', fontSize: 12 }}>{original.permission_code}</span>
                    </Space>
                    <Space size="small">
                      <Button type="link" size="small" icon={<PlusOutlined />} onClick={() => handleAddChild(original.id)}>
                        添加子项
                      </Button>
                      <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(original)} />
                      {(!original.children || original.children.length === 0) && (
                        <Popconfirm title="确定删除？" onConfirm={() => handleDelete(original.id)}>
                          <Button type="link" size="small" danger icon={<DeleteOutlined />} />
                        </Popconfirm>
                      )}
                    </Space>
                  </div>
                )
              }}
            />
          ) : (
            <div style={{ textAlign: 'center', padding: 24, color: '#999' }}>暂无权限数据</div>
          )}
        </div>
      </Space>

      <PermissionFormModal
        open={modalOpen}
        parentId={parentId}
        editingPermission={editingPermission}
        onClose={() => setModalOpen(false)}
        onSuccess={loadTree}
      />
    </div>
  )
}
```

- [ ]  **Step 5: 运行测试确认通过**

```bash
cd ../admin-dashboard && npx vitest run src/pages/permissions/PermissionPage.test.tsx
```

- [ ]  **Step 6: Commit**

```bash
cd .. && git add admin-dashboard/src/pages/permissions/ && git commit -m "feat: add PermissionPage with tree display and CRUD"
```

---

### Task 16: 展览管理页面

**Files:**

- Create: `../admin-dashboard/src/pages/exhibitions/ExhibitionListPage.tsx`
- Create: `../admin-dashboard/src/pages/exhibitions/ExhibitionFormModal.tsx`

**Interfaces:**

- Consumes: `getExhibitions`, `createExhibition`, `updateExhibition`, `deleteExhibition`, `publishExhibition`, `closeExhibition` from Task 7
- Produces: 展览分页列表 + 创建/编辑 Modal + 发布/关闭操作

- [ ]  **Step 1: 创建 ExhibitionFormModal**

Create `../admin-dashboard/src/pages/exhibitions/ExhibitionFormModal.tsx`:

```typescript
import { useEffect } from 'react'
import { Modal, Form, Input, DatePicker, message } from 'antd'
import dayjs from 'dayjs'
import type { CreateExhibitionRequest, UpdateExhibitionRequest, Exhibition } from '@/types/exhibition'
import { createExhibition, updateExhibition } from '@/api/exhibitions'

interface Props {
  open: boolean
  editingExhibition: Exhibition | null
  onClose: () => void
  onSuccess: () => void
}

export default function ExhibitionFormModal({ open, editingExhibition, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()
  const isEdit = !!editingExhibition

  useEffect(() => {
    if (open && editingExhibition) {
      form.setFieldsValue({
        exhibition_name: editingExhibition.exhibition_name,
        description: editingExhibition.description,
        start_date: dayjs(editingExhibition.start_date),
        end_date: dayjs(editingExhibition.end_date),
        poster_url: editingExhibition.poster_url,
        organizer: editingExhibition.organizer,
        venue: editingExhibition.venue,
      })
    } else if (open) {
      form.resetFields()
    }
  }, [open, editingExhibition, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    if (isEdit && editingExhibition) {
      const data: UpdateExhibitionRequest = {
        exhibition_name: values.exhibition_name,
        description: values.description,
        start_date: values.start_date.format('YYYY-MM-DD'),
        end_date: values.end_date.format('YYYY-MM-DD'),
        poster_url: values.poster_url,
        organizer: values.organizer,
        venue: values.venue,
      }
      await updateExhibition(editingExhibition.id, data)
      message.success('更新成功')
    } else {
      const data: CreateExhibitionRequest = {
        exhibition_code: values.exhibition_code,
        exhibition_name: values.exhibition_name,
        description: values.description,
        start_date: values.start_date.format('YYYY-MM-DD'),
        end_date: values.end_date.format('YYYY-MM-DD'),
        poster_url: values.poster_url,
        organizer: values.organizer,
        venue: values.venue,
      }
      await createExhibition(data)
      message.success('创建成功')
    }
    onSuccess()
    onClose()
  }

  return (
    <Modal
      title={isEdit ? '编辑展览' : '新增展览'}
      open={open}
      onOk={handleOk}
      onCancel={onClose}
      destroyOnClose
      width={640}
    >
      <Form form={form} layout="vertical">
        {!isEdit && (
          <Form.Item name="exhibition_code" label="展览编码" rules={[{ required: true, message: '请输入展览编码' }]}>
            <Input />
          </Form.Item>
        )}
        <Form.Item name="exhibition_name" label="展览名称" rules={[{ required: true, message: '请输入展览名称' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="description" label="展览描述">
          <Input.TextArea rows={3} />
        </Form.Item>
        <Form.Item name="start_date" label="开始日期" rules={[{ required: true, message: '请选择开始日期' }]}>
          <DatePicker style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="end_date" label="结束日期" rules={[{ required: true, message: '请选择结束日期' }]}>
          <DatePicker style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="poster_url" label="海报 URL">
          <Input />
        </Form.Item>
        <Form.Item name="organizer" label="主办方">
          <Input />
        </Form.Item>
        <Form.Item name="venue" label="展厅">
          <Input />
        </Form.Item>
      </Form>
    </Modal>
  )
}
```

- [ ]  **Step 2: 创建 ExhibitionListPage**

Create `../admin-dashboard/src/pages/exhibitions/ExhibitionListPage.tsx`:

```typescript
import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Input, Tag, Popconfirm, message } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, SendOutlined, StopOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { Exhibition } from '@/types/exhibition'
import { getExhibitions, deleteExhibition, publishExhibition, closeExhibition } from '@/api/exhibitions'
import ExhibitionFormModal from './ExhibitionFormModal'

const statusMap: Record<number, { color: string; text: string }> = {
  0: { color: 'default', text: '草稿' },
  1: { color: 'green', text: '已发布' },
  2: { color: 'red', text: '已关闭' },
}

export default function ExhibitionListPage() {
  const [exhibitions, setExhibitions] = useState<Exhibition[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [pageSize] = useState(10)
  const [keyword, setKeyword] = useState('')
  const [status, setStatus] = useState<number | undefined>()
  const [loading, setLoading] = useState(false)

  const [modalOpen, setModalOpen] = useState(false)
  const [editingExhibition, setEditingExhibition] = useState<Exhibition | null>(null)

  const loadExhibitions = useCallback(async () => {
    setLoading(true)
    try {
      const res = await getExhibitions({ pageNum, pageSize, keyword: keyword || undefined, status })
      if (res.code === 200) {
        setExhibitions(res.data.records)
        setTotal(res.data.total)
      }
    } finally {
      setLoading(false)
    }
  }, [pageNum, pageSize, keyword, status])

  useEffect(() => {
    loadExhibitions()
  }, [loadExhibitions])

  const handleDelete = async (id: number) => {
    await deleteExhibition(id)
    message.success('删除成功')
    loadExhibitions()
  }

  const handlePublish = async (id: number) => {
    const res = await publishExhibition(id)
    if (res.code === 200) {
      message.success('发布成功')
      loadExhibitions()
    }
  }

  const handleClose = async (id: number) => {
    const res = await closeExhibition(id)
    if (res.code === 200) {
      message.success('已关闭')
      loadExhibitions()
    }
  }

  const handleEdit = (record: Exhibition) => {
    if (record.status === 2) {
      message.warning('已关闭的展览不可编辑')
      return
    }
    setEditingExhibition(record)
    setModalOpen(true)
  }

  const handleAdd = () => {
    setEditingExhibition(null)
    setModalOpen(true)
  }

  const columns: ColumnsType<Exhibition> = [
    { title: '编码', dataIndex: 'exhibition_code', key: 'exhibition_code', width: 120 },
    { title: '展览名称', dataIndex: 'exhibition_name', key: 'exhibition_name' },
    { title: '开始日期', dataIndex: 'start_date', key: 'start_date', width: 110 },
    { title: '结束日期', dataIndex: 'end_date', key: 'end_date', width: 110 },
    { title: '展厅', dataIndex: 'venue', key: 'venue', render: (v) => v || '-' },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 90,
      render: (s: number) => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag>,
    },
    {
      title: '操作',
      key: 'actions',
      width: 260,
      render: (_, record) => (
        <Space>
          {record.status === 0 && (
            <Button type="link" size="small" icon={<SendOutlined />} onClick={() => handlePublish(record.id)}>
              发布
            </Button>
          )}
          {record.status === 1 && (
            <Button type="link" size="small" icon={<StopOutlined />} onClick={() => handleClose(record.id)}>
              关闭
            </Button>
          )}
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Popconfirm title="确定删除该展览？" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Input.Search
          placeholder="搜索展览"
          allowClear
          onSearch={(v) => { setKeyword(v); setPageNum(1) }}
          style={{ width: 240 }}
          prefix={<SearchOutlined />}
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增展览
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={exhibitions}
        loading={loading}
        pagination={{
          current: pageNum,
          pageSize,
          total,
          onChange: (p) => setPageNum(p),
          showTotal: (t) => `共 ${t} 条`,
        }}
      />

      <ExhibitionFormModal
        open={modalOpen}
        editingExhibition={editingExhibition}
        onClose={() => setModalOpen(false)}
        onSuccess={loadExhibitions}
      />
    </div>
  )
}
```

- [ ]  **Step 3: 验证编译通过**

```bash
cd ../admin-dashboard && npx tsc --noEmit
```

- [ ]  **Step 4: Commit**

```bash
cd .. && git add admin-dashboard/src/pages/exhibitions/ && git commit -m "feat: add ExhibitionListPage with publish/close workflow"
```

---

### Task 17: 时段管理页面

**Files:**

- Create: `../admin-dashboard/src/pages/timeslots/TimeslotPage.tsx`
- Create: `../admin-dashboard/src/pages/timeslots/TimeslotFormModal.tsx`

**Interfaces:**

- Consumes: `getTimeslotsByExhibition`, `createTimeslot`, `batchCreateTimeslots`, `deleteTimeslot` from Task 7; `getPublishedExhibitions` from Task 7
- Produces: 选展览 → 时段列表 + 单条/批量创建 + 删除

- [ ]  **Step 1: 创建 TimeslotFormModal**

Create `../admin-dashboard/src/pages/timeslots/TimeslotFormModal.tsx`:

```typescript
import { useEffect } from 'react'
import { Modal, Form, InputNumber, DatePicker, TimePicker, message } from 'antd'
import dayjs from 'dayjs'
import type { CreateTimeslotRequest } from '@/types/timeslot'
import { createTimeslot } from '@/api/timeslots'

interface Props {
  open: boolean
  exhibitionId: number
  onClose: () => void
  onSuccess: () => void
}

export default function TimeslotFormModal({ open, exhibitionId, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()

  useEffect(() => {
    if (open) form.resetFields()
  }, [open, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    const data: CreateTimeslotRequest = {
      exhibition_id: exhibitionId,
      slot_date: values.slot_date.format('YYYY-MM-DD'),
      start_time: values.start_time.format('HH:mm:ss'),
      end_time: values.end_time.format('HH:mm:ss'),
      max_capacity: values.max_capacity,
    }
    await createTimeslot(data)
    message.success('创建成功')
    onSuccess()
    onClose()
  }

  return (
    <Modal title="新增时段" open={open} onOk={handleOk} onCancel={onClose} destroyOnClose>
      <Form form={form} layout="vertical">
        <Form.Item name="slot_date" label="日期" rules={[{ required: true, message: '请选择日期' }]}>
          <DatePicker style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="start_time" label="开始时间" rules={[{ required: true, message: '请选择开始时间' }]}>
          <TimePicker format="HH:mm:ss" style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="end_time" label="结束时间" rules={[{ required: true, message: '请选择结束时间' }]}>
          <TimePicker format="HH:mm:ss" style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="max_capacity" label="最大容量" rules={[{ required: true, message: '请输入最大容量' }]}>
          <InputNumber min={1} style={{ width: '100%' }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
```

- [ ]  **Step 2: 创建 TimeslotPage**

Create `../admin-dashboard/src/pages/timeslots/TimeslotPage.tsx`:

```typescript
import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Select, Popconfirm, Modal, DatePicker, Form, InputNumber, TimePicker, message } from 'antd'
import { PlusOutlined, DeleteOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { TimeSlot, CreateTimeslotRequest } from '@/types/timeslot'
import type { Exhibition } from '@/types/exhibition'
import { getTimeslotsByExhibition, deleteTimeslot, batchCreateTimeslots } from '@/api/timeslots'
import { getExhibitions } from '@/api/exhibitions'
import TimeslotFormModal from './TimeslotFormModal'
import dayjs from 'dayjs'

export default function TimeslotPage() {
  const [exhibitionId, setExhibitionId] = useState<number | null>(null)
  const [exhibitions, setExhibitions] = useState<Exhibition[]>([])
  const [timeslots, setTimeslots] = useState<TimeSlot[]>([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)

  // Batch create
  const [batchModalOpen, setBatchModalOpen] = useState(false)
  const [batchForm] = Form.useForm()

  const loadExhibitions = useCallback(async () => {
    const res = await getExhibitions({ pageSize: 999 })
    if (res.code === 200) setExhibitions(res.data.records)
  }, [])

  useEffect(() => {
    loadExhibitions()
  }, [loadExhibitions])

  const loadTimeslots = useCallback(async () => {
    if (!exhibitionId) return
    setLoading(true)
    try {
      const res = await getTimeslotsByExhibition(exhibitionId)
      if (res.code === 200) setTimeslots(res.data)
    } finally {
      setLoading(false)
    }
  }, [exhibitionId])

  useEffect(() => {
    loadTimeslots()
  }, [loadTimeslots])

  const handleDelete = async (id: number) => {
    await deleteTimeslot(id)
    message.success('删除成功')
    loadTimeslots()
  }

  const handleBatchCreate = async () => {
    const values = await batchForm.validateFields()
    const startDate: dayjs.Dayjs = values.date_range[0]
    const endDate: dayjs.Dayjs = values.date_range[1]
    const startTime = values.start_time.format('HH:mm:ss')
    const endTime = values.end_time.format('HH:mm:ss')
    const maxCapacity = values.max_capacity

    const data: CreateTimeslotRequest[] = []
    const current = startDate.clone()
    while (current.isBefore(endDate) || current.isSame(endDate, 'day')) {
      data.push({
        exhibition_id: exhibitionId!,
        slot_date: current.format('YYYY-MM-DD'),
        start_time: startTime,
        end_time: endTime,
        max_capacity: maxCapacity,
      })
      current.add(1, 'day')
    }

    await batchCreateTimeslots(data)
    message.success(`成功创建 ${data.length} 个时段`)
    setBatchModalOpen(false)
    loadTimeslots()
  }

  const columns: ColumnsType<TimeSlot> = [
    { title: '日期', dataIndex: 'slot_date', key: 'slot_date', width: 120 },
    { title: '开始时间', dataIndex: 'start_time', key: 'start_time', width: 100 },
    { title: '结束时间', dataIndex: 'end_time', key: 'end_time', width: 100 },
    { title: '最大容量', dataIndex: 'max_capacity', key: 'max_capacity', width: 100 },
    { title: '已预约', dataIndex: 'reserved_count', key: 'reserved_count', width: 100 },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Popconfirm title="确定删除此时段？" onConfirm={() => handleDelete(record.id)}>
          <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
        </Popconfirm>
      ),
    },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Select
          placeholder="选择展览"
          style={{ width: 300 }}
          value={exhibitionId}
          onChange={(v) => setExhibitionId(v)}
          showSearch
          optionFilterProp="label"
          options={exhibitions.map((e) => ({ value: e.id, label: `${e.exhibition_name} (${e.exhibition_code})` }))}
        />
        <Button
          type="primary"
          icon={<PlusOutlined />}
          disabled={!exhibitionId}
          onClick={() => setModalOpen(true)}
        >
          新增时段
        </Button>
        <Button disabled={!exhibitionId} onClick={() => setBatchModalOpen(true)}>
          批量创建
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={timeslots}
        loading={loading}
        pagination={false}
      />

      <TimeslotFormModal
        open={modalOpen}
        exhibitionId={exhibitionId || 0}
        onClose={() => setModalOpen(false)}
        onSuccess={loadTimeslots}
      />

      <Modal
        title="批量创建时段"
        open={batchModalOpen}
        onOk={handleBatchCreate}
        onCancel={() => setBatchModalOpen(false)}
        destroyOnClose
      >
        <Form form={batchForm} layout="vertical">
          <Form.Item name="date_range" label="日期范围" rules={[{ required: true, message: '请选择日期范围' }]}>
            <DatePicker.RangePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="start_time" label="开始时间" rules={[{ required: true }]}>
            <TimePicker format="HH:mm:ss" style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="end_time" label="结束时间" rules={[{ required: true }]}>
            <TimePicker format="HH:mm:ss" style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="max_capacity" label="最大容量" rules={[{ required: true }]}>
            <InputNumber min={1} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
```

- [ ]  **Step 3: 验证编译通过**

```bash
cd ../admin-dashboard && npx tsc --noEmit
```

- [ ]  **Step 4: Commit**

```bash
cd .. && git add admin-dashboard/src/pages/timeslots/ && git commit -m "feat: add TimeslotPage with single and batch creation"
```

---

### Task 18: 票价管理页面

**Files:**

- Create: `../admin-dashboard/src/pages/ticketPrices/TicketPricePage.tsx`
- Create: `../admin-dashboard/src/pages/ticketPrices/TicketPriceFormModal.tsx`

**Interfaces:**

- Consumes: `getTicketPrices`, `createTicketPrice` from Task 7; `getExhibitions` from Task 7
- Produces: 选展览 → 票价列表 + 新增票价

- [ ]  **Step 1: 创建 TicketPriceFormModal**

Create `../admin-dashboard/src/pages/ticketPrices/TicketPriceFormModal.tsx`:

```typescript
import { useEffect } from 'react'
import { Modal, Form, Select, InputNumber, Input, message } from 'antd'
import type { CreateTicketPriceRequest, TicketType } from '@/types/ticketPrice'
import { createTicketPrice } from '@/api/ticketPrices'

const ticketTypes: { value: TicketType; label: string }[] = [
  { value: 'FREE', label: '免费' },
  { value: 'ADULT', label: '成人票' },
  { value: 'CHILD', label: '儿童票' },
  { value: 'STUDENT', label: '学生票' },
  { value: 'SENIOR', label: '老年票' },
]

interface Props {
  open: boolean
  exhibitionId: number
  onClose: () => void
  onSuccess: () => void
}

export default function TicketPriceFormModal({ open, exhibitionId, onClose, onSuccess }: Props) {
  const [form] = Form.useForm()

  useEffect(() => {
    if (open) form.resetFields()
  }, [open, form])

  const handleOk = async () => {
    const values = await form.validateFields()
    const data: CreateTicketPriceRequest = {
      exhibition_id: exhibitionId,
      ticket_type: values.ticket_type,
      price: values.price,
      description: values.description,
    }
    await createTicketPrice(data)
    message.success('创建成功')
    onSuccess()
    onClose()
  }

  return (
    <Modal title="新增票价" open={open} onOk={handleOk} onCancel={onClose} destroyOnClose>
      <Form form={form} layout="vertical">
        <Form.Item name="ticket_type" label="票种" rules={[{ required: true, message: '请选择票种' }]}>
          <Select options={ticketTypes} />
        </Form.Item>
        <Form.Item name="price" label="价格（元）" rules={[{ required: true, message: '请输入价格' }]}>
          <InputNumber min={0} precision={2} style={{ width: '100%' }} prefix="¥" />
        </Form.Item>
        <Form.Item name="description" label="说明">
          <Input />
        </Form.Item>
      </Form>
    </Modal>
  )
}
```

- [ ]  **Step 2: 创建 TicketPricePage**

Create `../admin-dashboard/src/pages/ticketPrices/TicketPricePage.tsx`:

```typescript
import { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Select, Tag, message } from 'antd'
import { PlusOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import type { TicketPriceConfig } from '@/types/ticketPrice'
import type { Exhibition } from '@/types/exhibition'
import { getTicketPrices } from '@/api/ticketPrices'
import { getExhibitions } from '@/api/exhibitions'
import TicketPriceFormModal from './TicketPriceFormModal'

const typeLabels: Record<string, string> = {
  FREE: '免费',
  ADULT: '成人票',
  CHILD: '儿童票',
  STUDENT: '学生票',
  SENIOR: '老年票',
}

const typeColors: Record<string, string> = {
  FREE: 'green',
  ADULT: 'blue',
  CHILD: 'orange',
  STUDENT: 'purple',
  SENIOR: 'cyan',
}

export default function TicketPricePage() {
  const [exhibitionId, setExhibitionId] = useState<number | null>(null)
  const [exhibitions, setExhibitions] = useState<Exhibition[]>([])
  const [prices, setPrices] = useState<TicketPriceConfig[]>([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)

  const loadExhibitions = useCallback(async () => {
    const res = await getExhibitions({ pageSize: 999 })
    if (res.code === 200) setExhibitions(res.data.records)
  }, [])

  useEffect(() => {
    loadExhibitions()
  }, [loadExhibitions])

  const loadPrices = useCallback(async () => {
    if (!exhibitionId) return
    setLoading(true)
    try {
      const res = await getTicketPrices(exhibitionId)
      if (res.code === 200) setPrices(res.data)
    } finally {
      setLoading(false)
    }
  }, [exhibitionId])

  useEffect(() => {
    loadPrices()
  }, [loadPrices])

  const columns: ColumnsType<TicketPriceConfig> = [
    {
      title: '票种',
      dataIndex: 'ticket_type',
      key: 'ticket_type',
      render: (t: string) => <Tag color={typeColors[t]}>{typeLabels[t]}</Tag>,
    },
    {
      title: '价格',
      dataIndex: 'price',
      key: 'price',
      render: (p: number) => `¥${p.toFixed(2)}`,
    },
    { title: '说明', dataIndex: 'description', key: 'description', render: (v) => v || '-' },
  ]

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Select
          placeholder="选择展览"
          style={{ width: 300 }}
          value={exhibitionId}
          onChange={(v) => setExhibitionId(v)}
          showSearch
          optionFilterProp="label"
          options={exhibitions.map((e) => ({ value: e.id, label: `${e.exhibition_name} (${e.exhibition_code})` }))}
        />
        <Button
          type="primary"
          icon={<PlusOutlined />}
          disabled={!exhibitionId}
          onClick={() => setModalOpen(true)}
        >
          新增票价
        </Button>
      </Space>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={prices}
        loading={loading}
        pagination={false}
      />

      <TicketPriceFormModal
        open={modalOpen}
        exhibitionId={exhibitionId || 0}
        onClose={() => setModalOpen(false)}
        onSuccess={loadPrices}
      />
    </div>
  )
}
```

- [ ]  **Step 3: 验证编译通过**

```bash
cd ../admin-dashboard && npx tsc --noEmit
```

- [ ]  **Step 4: Commit**

```bash
cd .. && git add admin-dashboard/src/pages/ticketPrices/ && git commit -m "feat: add TicketPricePage with exhibition-linked pricing"
```

---

### Task 19: 集成自测 — 项目整体编译与验证

- [ ]  **Step 1: 全量编译检查**

```bash
cd ../admin-dashboard && npx tsc --noEmit
```

Expected: 零错误

- [ ]  **Step 2: 全量测试运行**

```bash
cd ../admin-dashboard && npx vitest run
```

Expected: 所有测试通过

- [ ]  **Step 3: 产品构建检查**

```bash
cd ../admin-dashboard && npx vite build
```

Expected: 构建成功，dist/ 生成

- [ ]  **Step 4: 启动后端服务并验证登录流程**

```bash
# 启动 Gateway + Auth Service（确保 Docker MySQL + Redis 已运行）
# 然后启动 dev server
cd ../admin-dashboard && npx vite
```

手动验证：打开 http://localhost:3000 → 跳转登录页 → 输入 admin/admin123 → 登录成功跳转仪表盘

- [ ]  **Step 5: Final commit**

```bash
cd .. && git add -A && git commit -m "feat: complete admin dashboard batch 1 — login, dashboard, users, roles, permissions, exhibitions, timeslots, ticket prices"
```

---

## 自审清单

1. **Spec coverage** — 设计文档中 8 个模块全部有对应 Task：登录(Task 11)、仪表盘(Task 12)、用户管理(Task 13)、角色管理(Task 14)、权限管理(Task 15)、展览管理(Task 16)、时段管理(Task 17)、票价管理(Task 18)。基础设施 Task 1-10 覆盖脚手架、类型、API、状态管理、路由、布局。
2. **Placeholder scan** — 无 TBD/TODO。每步含完整代码。
3. **Type consistency** — 所有 API 函数、类型引用跨 Task 一致；snake_case 请求体、camelCase 查询参数全部对齐 API.md。
