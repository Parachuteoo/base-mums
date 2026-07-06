# 管理后台（第二批）实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 新增订单管理、门票查询、核销记录三个页面，整合退款处理和对账报表

**Architecture:** 在第一批 admin-dashboard 基础上扩展，新增 3 个 API 层 + 3 种 TypeScript 类型 + 3 个页面组件 + 路由/菜单更新

**Tech Stack:** React 18.3, TypeScript 5.5, Ant Design 5.22, Zustand 4.5, React Router v6.26, Axios 1.7, Vitest 2.0

## Global Constraints

- 强制 TDD：每个组件先写测试，确认失败，再写实现
- 请求体字段用 snake_case，URL 参数用 camelCase
- 响应格式：`{ code: number, message: string, data: T, success: boolean }`
- 所有 API 请求走 `http://localhost:8080`
- 金额统一展示 `¥0.00`
- 沿用第一批的深红顶栏 + 深色侧边栏 + Ant Design Table/Modal

---

## 新增文件结构

```
admin-dashboard/src/
├── api/
│   ├── orders.ts              # 订单 API（新增）
│   ├── tickets.ts             # 门票查询 API（新增）
│   └── verification.ts        # 核销记录 API（新增）
├── types/
│   ├── order.ts               # 订单类型（新增）
│   ├── ticket.ts              # 门票类型（新增）
│   └── verification.ts        # 核销类型（新增）
├── pages/
│   ├── orders/
│   │   ├── OrderListPage.tsx      # 订单列表 + 创建/支付/退款/对账
│   │   └── OrderListPage.test.tsx
│   ├── tickets/
│   │   ├── TicketQueryPage.tsx    # 门票查询
│   │   └── TicketQueryPage.test.tsx
│   └── verify/
│       ├── VerifyRecordPage.tsx   # 核销记录 + 在馆人数
│       └── VerifyRecordPage.test.tsx
├── router/index.tsx           # 新增 3 条路由
├── components/MainLayout.tsx  # 侧边栏新增 3 个菜单项
```

---

### Task B2-1: Order 类型 + API 层
**Create 2 files, 机械转录**

- Create: `../admin-dashboard/src/types/order.ts`
- Create: `../admin-dashboard/src/api/orders.ts`

```typescript
// types/order.ts
export interface PaymentOrder {
  id: number
  order_no: string
  user_id: number
  exhibition_id: number
  slot_id: number
  total_amount: number
  paid_amount: number
  refund_amount: number
  order_status: string // UNPAID | PAID | PARTIAL_REFUND | FULL_REFUND | CLOSED
  payment_method: string | null
  transaction_id: string | null
  paid_time: string | null
  remark: string | null
  create_time: string
  items?: OrderItem[]
  tickets?: TicketInfo[]
}

export interface OrderItem {
  id: number
  order_no: string
  ticket_type: string
  quantity: number
  unit_price: number
  subtotal: number
}

export interface TicketInfo {
  id: number
  ticket_no: string
  ticket_type: string
  verify_status: string // UNUSED | USED | REFUNDED
}

export interface OrderQuery {
  pageNum?: number
  pageSize?: number
  orderStatus?: string
  startDate?: string
  endDate?: string
  keyword?: string
}

export interface CreateOrderRequest {
  user_id: number
  exhibition_id: number
  slot_id: number
  items: { ticket_type: string; quantity: number; unit_price?: number }[]
  remark?: string
}

export interface PayOrderRequest {
  order_no: string
  payment_method: string // WECHAT | ALIPAY | COUNTER_CASH
}

export interface RefundRequest {
  order_no: string
  refund_reason: string
  ticket_ids?: number[]
  operator_id: number
}

export interface ReconciliationReport {
  date: string
  total_orders: number
  total_amount: number
  total_refunds: number
  total_refund_amount: number
  net_amount: number
}

// api/orders.ts
import { api } from './client'
import type { ApiResponse, PageResult } from '@/types/api'
import type {
  PaymentOrder, OrderQuery, CreateOrderRequest,
  PayOrderRequest, RefundRequest, ReconciliationReport,
} from '@/types/order'

export async function getOrders(query: OrderQuery): Promise<ApiResponse<PageResult<PaymentOrder>>> {
  const res = await api.get<ApiResponse<PageResult<PaymentOrder>>>('/api/payment/order/page', { params: query })
  return res.data
}

export async function getOrder(orderNo: string): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.get<ApiResponse<PaymentOrder>>(`/api/payment/order/${orderNo}`)
  return res.data
}

export async function createOrder(data: CreateOrderRequest): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.post<ApiResponse<PaymentOrder>>('/api/payment/order/create', data)
  return res.data
}

export async function payOrder(data: PayOrderRequest): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.post<ApiResponse<PaymentOrder>>('/api/payment/order/pay', data)
  return res.data
}

export async function refundOrder(data: RefundRequest): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.post<ApiResponse<PaymentOrder>>('/api/payment/order/refund', data)
  return res.data
}

export async function onsiteOrder(data: CreateOrderRequest): Promise<ApiResponse<PaymentOrder>> {
  const res = await api.post<ApiResponse<PaymentOrder>>('/api/payment/order/onsite', data)
  return res.data
}

export async function getReconciliation(date: string): Promise<ApiResponse<ReconciliationReport>> {
  const res = await api.get<ApiResponse<ReconciliationReport>>('/api/payment/reconciliation', { params: { date } })
  return res.data
}
```

- [ ] Verify `npx tsc --noEmit` in admin-dashboard
- [ ] Commit

---

### Task B2-2: Ticket 类型 + API 层
**Create 2 files, 机械转录**

```typescript
// types/ticket.ts
export interface Ticket {
  id: number
  ticket_no: string
  order_no: string
  ticket_type: string
  verify_status: string // UNUSED | USED | REFUNDED
  verify_time: string | null
  create_time: string
}

// api/tickets.ts
import { api } from './client'
import type { ApiResponse } from '@/types/api'
import type { Ticket } from '@/types/ticket'

export async function getMyTickets(): Promise<ApiResponse<Ticket[]>> {
  const res = await api.get<ApiResponse<Ticket[]>>('/api/ticket/my-tickets')
  return res.data
}

export async function getTicketsByOrder(orderNo: string): Promise<ApiResponse<Ticket[]>> {
  const res = await api.get<ApiResponse<Ticket[]>>(`/api/ticket/by-order/${orderNo}`)
  return res.data
}
```

- [ ] Verify `npx tsc --noEmit`
- [ ] Commit

---

### Task B2-3: Verification 类型 + API 层
**Create 2 files, 机械转录**

```typescript
// types/verification.ts
export interface VerifyRecord {
  id: number
  ticket_no: string
  verify_result: string // SUCCESS | FAILED | DUPLICATE
  device_id: string | null
  operator_id: number | null
  verify_time: string
}

export interface OccupancyData {
  exhibition_id: number
  current_count: number
  max_capacity: number
}

// api/verification.ts
import { api } from './client'
import type { ApiResponse } from '@/types/api'
import type { OccupancyData } from '@/types/verification'

export async function getOccupancy(exhibitionId: number): Promise<ApiResponse<OccupancyData>> {
  const res = await api.get<ApiResponse<OccupancyData>>(`/api/verify/occupancy/${exhibitionId}`)
  return res.data
}
```

- [ ] Verify `npx tsc --noEmit`
- [ ] Commit

---

### Task B2-4: 订单管理页面

**Files:**
- Create: `../admin-dashboard/src/pages/orders/OrderListPage.tsx`
- Create: `../admin-dashboard/src/pages/orders/OrderListPage.test.tsx`

**功能：**
- 订单分页列表（订单号、用户ID、金额、状态标签、时间）
- 搜索栏（订单号 + 状态下拉 + 日期范围）
- 详情弹窗（订单明细 + 关联门票列表）
- 创建订单 Modal（选展览 → 时段 → 票种+数量）
- 支付按钮（仅 UNPAID）
- 退款弹窗（勾选退票 + 退款原因）
- 现场售票按钮
- 对账报表弹窗（选日期 → 显示统计）

- [ ] **TDD:** test first → fail → implement → pass
- [ ] Run: `npx vitest run src/pages/orders/OrderListPage.test.tsx`
- [ ] Commit

---

### Task B2-5: 门票查询页面

**Files:**
- Create: `../admin-dashboard/src/pages/tickets/TicketQueryPage.tsx`
- Create: `../admin-dashboard/src/pages/tickets/TicketQueryPage.test.tsx`

**功能：**
- 门票列表（票号、订单号、票种、核销状态标签）
- 按订单号搜索
- 纯查询，无增删改

- [ ] **TDD:** test first → fail → implement → pass
- [ ] Commit

---

### Task B2-6: 核销记录页面

**Files:**
- Create: `../admin-dashboard/src/pages/verify/VerifyRecordPage.tsx`
- Create: `../admin-dashboard/src/pages/verify/VerifyRecordPage.test.tsx`

**功能：**
- 在馆人数卡片（按展览查询，实时显示 current/max）
- 核销记录列表（票号、结果标签、设备ID、操作人、时间）

> 注意：核销记录列表后端暂未提供分页接口，先做在馆人数卡片，核销记录表后续 API 就绪再补。

- [ ] **TDD:** test first → fail → implement → pass
- [ ] Commit

---

### Task B2-7: 路由 + 菜单更新

**Files:**
- Modify: `../admin-dashboard/src/router/index.tsx` — 新增 `/orders`, `/tickets`, `/verify` 路由
- Modify: `../admin-dashboard/src/components/MainLayout.tsx` — 侧边栏新增 3 个菜单项

```typescript
// 新增路由
{ path: '/orders', element: wrap('order:list', <OrderListPage />) },
{ path: '/tickets', element: wrap('ticket:list', <TicketQueryPage />) },
{ path: '/verify', element: wrap('verify:list', <VerifyRecordPage />) },

// 新增菜单项
{ key: '/orders', icon: <ShoppingCartOutlined />, label: '订单管理' },
{ key: '/tickets', icon: <QrcodeOutlined />, label: '门票查询' },
{ key: '/verify', icon: <SafetyCertificateOutlined />, label: '核销记录' },
```

- [ ] Commit

---

### Task B2-8: 集成自测

- [ ] `npx tsc --noEmit` — 零错误
- [ ] `npx vitest run` — 全量通过
- [ ] `npx vite build` — 构建成功
- [ ] Final commit

---

## 自审清单

1. **Spec coverage** — 订单管理(B2-4)、门票查询(B2-5)、核销记录(B2-6)、路由菜单(B2-7) 全覆盖
2. **Placeholder scan** — 无 TBD/TODO
3. **Type consistency** — snake_case 请求体、camelCase 参数、ApiResponse<T> 统一包装
