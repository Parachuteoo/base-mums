import { lazy, Suspense } from 'react'
import { createBrowserRouter, Navigate, type RouteObject } from 'react-router-dom'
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
const OrderListPage = lazy(() => import('@/pages/orders/OrderListPage'))
const TicketQueryPage = lazy(() => import('@/pages/tickets/TicketQueryPage'))
const VerifyRecordPage = lazy(() => import('@/pages/verify/VerifyRecordPage'))
const DashboardV2Page = lazy(() => import('@/pages/dashboardV2/DashboardV2Page'))
const GuidePage = lazy(() => import('@/pages/guides/GuidePage'))
const MemberPage = lazy(() => import('@/pages/members/MemberPage'))
const CouponPage = lazy(() => import('@/pages/coupons/CouponPage'))
const FilePage = lazy(() => import('@/pages/files/FilePage'))
const NotificationPage = lazy(() => import('@/pages/notifications/NotificationPage'))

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

const routes: RouteObject[] = [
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
  {
    path: '/orders',
    element: wrap('order:list', <OrderListPage />),
  },
  {
    path: '/tickets',
    element: wrap('ticket:list', <TicketQueryPage />),
  },
  {
    path: '/verify',
    element: wrap('verify:list', <VerifyRecordPage />),
  },
  {
    path: '/dashboard-v2',
    element: wrap('report:view', <DashboardV2Page />),
  },
  {
    path: '/guides',
    element: wrap('guide:add', <GuidePage />),
  },
  {
    path: '/members',
    element: wrap('member:list', <MemberPage />),
  },
  {
    path: '/coupons',
    element: wrap('coupon:manage', <CouponPage />),
  },
  {
    path: '/files',
    element: <Suspense fallback={<Loading />}><FilePage /></Suspense>,
  },
  {
    path: '/notifications',
    element: <Suspense fallback={<Loading />}><NotificationPage /></Suspense>,
  },
]

export const router = createBrowserRouter(routes)
export { routes }
