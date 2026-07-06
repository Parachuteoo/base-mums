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
  ShoppingCartOutlined,
  QrcodeOutlined,
  FundOutlined,
  CustomerServiceOutlined,
  IdcardOutlined,
  GiftOutlined,
  FileOutlined,
  BellOutlined,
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
  children?: MenuItem[]
}

const menuItems: MenuItem[] = [
  { key: '/dashboard', icon: <DashboardOutlined />, label: '仪表盘' },
  { key: '/users', icon: <UserOutlined />, label: '用户管理' },
  { key: '/roles', icon: <TeamOutlined />, label: '角色管理' },
  { key: '/permissions', icon: <SafetyCertificateOutlined />, label: '权限管理' },
  { key: '/exhibitions', icon: <PictureOutlined />, label: '展览管理' },
  { key: '/timeslots', icon: <ClockCircleOutlined />, label: '时段管理' },
  { key: '/ticket-prices', icon: <DollarOutlined />, label: '票价管理' },
  { key: '/orders', icon: <ShoppingCartOutlined />, label: '订单管理' },
  { key: '/tickets', icon: <QrcodeOutlined />, label: '门票查询' },
  { key: '/verify', icon: <SafetyCertificateOutlined />, label: '核销记录' },
  { key: '/dashboard-v2', icon: <FundOutlined />, label: '数据大屏' },
  { key: '/guides', icon: <CustomerServiceOutlined />, label: '讲解员管理' },
  { key: '/members', icon: <IdcardOutlined />, label: '会员管理' },
  { key: '/coupons', icon: <GiftOutlined />, label: '优惠券管理' },
  { key: '/files', icon: <FileOutlined />, label: '文件管理' },
  { key: '/notifications', icon: <BellOutlined />, label: '通知中心' },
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
            {collapsed ? '🏛' : 'Base Mums 博物馆'}
          </span>
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems as any}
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
