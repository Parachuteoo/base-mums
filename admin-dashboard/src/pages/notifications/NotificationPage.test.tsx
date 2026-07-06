import { describe, it, expect, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import NotificationPage from './NotificationPage'

Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: vi.fn().mockImplementation((query: string) => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: vi.fn(),
    removeListener: vi.fn(),
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
    dispatchEvent: vi.fn(),
  })),
})

vi.mock('@/api/common', () => ({
  getNotifications: vi.fn().mockResolvedValue({
    code: 200,
    data: {
      total: 2,
      records: [
        {
          id: 1,
          title: '系统通知',
          content: '欢迎使用博物馆管理系统',
          is_read: 0,
          create_time: '2026-07-06 10:00:00',
        },
        {
          id: 2,
          title: '订单提醒',
          content: '您的订单已支付成功，请查收',
          is_read: 1,
          create_time: '2026-07-06 11:00:00',
        },
      ],
    },
  }),
  markRead: vi.fn().mockResolvedValue({ code: 200 }),
}))

describe('NotificationPage', () => {
  it('should render notifications list', async () => {
    render(
      <MemoryRouter>
        <NotificationPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('系统通知')).toBeDefined()
    })
    expect(screen.getByText('订单提醒')).toBeDefined()
  })

  it('should render status tags', async () => {
    render(
      <MemoryRouter>
        <NotificationPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('未读')).toBeDefined()
      expect(screen.getByText('已读')).toBeDefined()
    })
  })
})
