# 管理后台（第三批）实现计划

> **Goal:** 新增数据大屏、讲解员管理、会员管理、优惠券管理、文件上传、通知中心

**Tech Stack:** React 18.3, TypeScript 5.5, Ant Design 5.22, ECharts 5.5, Zustand 4.5, React Router v6

## Global Constraints

- 强制 TDD
- 请求体 snake_case，URL 参数 camelCase
- 金额展示 `¥0.00`
- 深红顶栏 + 深色侧边栏（数据大屏除外：全屏深色）

---

### Task B3-1: Guide + Member + Coupon 类型与 API

Create these files at `../admin-dashboard/src/`:

```typescript
// types/guide.ts
export interface Guide {
  id: number; name: string; phone: string; languages: string; bio: string | null
  avatar_url: string | null; status: number; rating: number; review_count: number
  create_time: string
}
export interface GuideQuery { page_num?: number; page_size?: number; keyword?: string; status?: number }
export interface CreateGuideRequest { name: string; phone: string; languages?: string; bio?: string; avatar_url?: string }
export interface GuideSchedule {
  id: number; guide_id: number; schedule_date: string; start_time: string; end_time: string
  max_appointments: number; booked_count: number
}
export interface CreateScheduleRequest { guide_id: number; schedule_date: string; start_time: string; end_time: string; max_appointments: number }
export interface GuideAppointment {
  id: number; guide_id: number; schedule_id: number; exhibition_id: number; user_id: number
  visitor_count: number; status: string; create_time: string
}
export interface GuideReview { id: number; guide_id: number; user_id: number; appointment_id: number; rating: number; content: string; create_time: string }

// api/guides.ts
import { api } from './client'; import type { ApiResponse, PageResult } from '@/types/api'
import type { Guide, GuideQuery, CreateGuideRequest, GuideSchedule, CreateScheduleRequest, GuideAppointment, GuideReview } from '@/types/guide'

export async function getGuides(q: GuideQuery) { return (await api.get<ApiResponse<PageResult<Guide>>>('/api/guide', { params: q })).data }
export async function createGuide(d: CreateGuideRequest) { return (await api.post<ApiResponse<Guide>>('/api/guide', d)).data }
export async function updateGuide(id: number, d: Partial<CreateGuideRequest>) { return (await api.put<ApiResponse<Guide>>(`/api/guide/${id}`, d)).data }
export async function setGuideStatus(id: number, status: number) { return (await api.put<ApiResponse<null>>(`/api/guide/${id}/status?status=${status}`)).data }
export async function deleteGuide(id: number) { return (await api.delete<ApiResponse<null>>(`/api/guide/${id}`)).data }
export async function getGuideSchedules(guideId: number) { return (await api.get<ApiResponse<GuideSchedule[]>>(`/api/guide-schedule/guide/${guideId}`)).data }
export async function createSchedule(d: CreateScheduleRequest) { return (await api.post<ApiResponse<GuideSchedule>>('/api/guide-schedule', d)).data }
export async function deleteSchedule(id: number) { return (await api.delete<ApiResponse<null>>(`/api/guide-schedule/${id}`)).data }
export async function getMyAppointments() { return (await api.get<ApiResponse<GuideAppointment[]>>('/api/guide-appointment/my')).data }
export async function cancelAppointment(id: number) { return (await api.put<ApiResponse<null>>(`/api/guide-appointment/${id}/cancel`)).data }
export async function completeAppointment(id: number) { return (await api.put<ApiResponse<null>>(`/api/guide-appointment/${id}/complete`)).data }
export async function getGuideReviews(guideId: number) { return (await api.get<ApiResponse<GuideReview[]>>(`/api/guide-review?guideId=${guideId}`)).data }

// types/member.ts
export interface Member {
  id: number; user_id: number; level: string; total_points: number; available_points: number
  member_card_no: string | null; card_expire_at: string | null
}
export interface PointRecord { id: number; user_id: number; points: number; type: string; ref_id: string | null; remark: string | null; create_time: string }

// api/members.ts
import { api } from './client'; import type { ApiResponse } from '@/types/api'; import type { Member, PointRecord } from '@/types/member'

export async function getMyMember() { return (await api.get<ApiResponse<Member>>('/api/member/me')).data }
export async function earnPoints(d: { user_id: number; points: number; type: string; ref_id?: string; remark?: string }) { return (await api.post<ApiResponse<Member>>('/api/member/earn-points', d)).data }
export async function spendPoints(d: { user_id: number; points: number; type: string; ref_id?: string; remark?: string }) { return (await api.post<ApiResponse<Member>>('/api/member/spend-points', d)).data }
export async function getPointRecords() { return (await api.get<ApiResponse<PointRecord[]>>('/api/member/records')).data }
export async function buyCard(userId: number, cardType: string) { return (await api.post<ApiResponse<Member>>(`/api/member/buy-card?userId=${userId}&cardType=${cardType}`)).data }

// types/coupon.ts
export interface CouponTemplate { id: number; name: string; type: string; discount_value: number; min_amount: number; total_quantity: number; points_required: number; description: string | null }
export interface UserCoupon { id: number; template_id: number; coupon_code: string; status: string; expire_time: string }

// api/coupons.ts
import { api } from './client'; import type { ApiResponse } from '@/types/api'; import type { CouponTemplate, UserCoupon } from '@/types/coupon'

export async function getCouponTemplates() { return (await api.get<ApiResponse<CouponTemplate[]>>('/api/coupon/templates')).data }
export async function createCouponTemplate(d: any) { return (await api.post<ApiResponse<CouponTemplate>>('/api/coupon/templates', d)).data }
export async function exchangeCoupon(templateId: number) { return (await api.post<ApiResponse<UserCoupon>>('/api/coupon/exchange', { template_id: templateId })).data }
export async function getMyCoupons() { return (await api.get<ApiResponse<UserCoupon[]>>('/api/coupon/my')).data }
export async function useCoupon(d: { coupon_code: string; order_no: string }) { return (await api.post<ApiResponse<null>>('/api/coupon/use', d)).data }

// types/common.ts
export interface UploadedFile { id: number; original_name: string; file_path: string; file_size: number; create_time: string }
export interface Notification { id: number; title: string; content: string; is_read: number; create_time: string }

// api/common.ts
import { api } from './client'; import type { ApiResponse } from '@/types/api'; import type { UploadedFile, Notification } from '@/types/common'

export async function uploadFile(file: File) { const fd = new FormData(); fd.append('file', file); return (await api.post<ApiResponse<UploadedFile>>('/api/file/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })).data }
export async function getNotifications(pageNum = 1, pageSize = 20) { return (await api.get<ApiResponse<{ total: number; records: Notification[] }>>('/api/notification/my', { params: { pageNum, pageSize } })).data }
export async function getUnreadCount() { return (await api.get<ApiResponse<number>>('/api/notification/unread-count')).data }
export async function markRead(id: number) { return (await api.put<ApiResponse<null>>(`/api/notification/${id}/read`)).data }
```

- [ ] Verify `npx tsc --noEmit`
- [ ] Commit

---

### Task B3-2: 数据大屏页面

**Files:** `../admin-dashboard/src/pages/dashboardV2/DashboardV2Page.tsx`, `.test.tsx`

**Design:** 全屏深色背景 (`#0a0a2e`)，无侧边栏（独立布局）。使用 echarts-for-react。

**Components:**
- 4 个 Statistic 卡片行（今日访客、今日收入、在馆人数、展览总数）
- 折线图：营收趋势（用日报/对账接口拼 7 天数据）
- 饼图：票种分布（模拟数据，后续接接口）
- 柱状图：核销率
- WebSocket 连接 `ws://localhost:8088/api/dashboard/ws` 推在馆人数

**Imports:** echarts-for-react, dayjs, antd Statistic/Card/Row/Col

- [ ] Create page + test, verify tsc + tests
- [ ] Commit

---

### Task B3-3: 讲解员管理页面

**Files:** `../admin-dashboard/src/pages/guides/GuidePage.tsx`, `.test.tsx`

**Tabs structure:**
- Tab 1 "讲解员": Table (name, phone, languages, status Tag, rating) + Create/Edit Modal + Status toggle + Delete
- Tab 2 "排班": Guide selector → Table (date, time range, max/booked) + Create schedule Modal (date picker + time pickers + max capacity) + Delete
- Tab 3 "预约": Table (guide name, user_id, exhibition_id, status, time) + Cancel/Complete buttons
- Tab 4 "评价": Table (guide name, rating stars, content, time)

All data from `@/api/guides`.

- [ ] Create page, verify tsc + tests
- [ ] Commit

---

### Task B3-4: 会员 + 优惠券 + 文件 + 通知页面

**Files:** 4 page pairs in `members/`, `coupons/`, `files/`, `notifications/`

- **MemberPage:** Table (user_id, level Tag, total/available points, card_no, expire) + 积分流水 Modal + 购买会员卡 Modal
- **CouponPage:** Table (name, type, discount, min_amount, quantity, points_required) + Create template Modal + 兑换 Modal
- **FilePage:** Upload (antd Upload + multipart) + 已上传文件列表
- **NotificationPage:** List (title, time, is_read Tag) + Mark read button

- [ ] Create 4 pages, verify tsc + tests
- [ ] Commit

---

### Task B3-5: 路由 + 菜单更新

Add 6 routes to router/index.tsx and 6 menu items to MainLayout.tsx + import QrcodeOutlined → add new icons: FundOutlined, CustomerServiceOutlined, IdcardOutlined, GiftOutlined, FileOutlined, BellOutlined.

- [ ] tsc --noEmit
- [ ] Commit

---

### Task B3-6: 集成自测

- [ ] `npx tsc --noEmit` zero errors
- [ ] `npx vitest run` all pass
- [ ] `npx vite build` success
- [ ] Final commit
