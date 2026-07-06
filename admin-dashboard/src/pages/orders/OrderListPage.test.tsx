import { describe, it, expect, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import OrderListPage from './OrderListPage'

// MatchMedia polyfill for Ant Design in jsdom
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

vi.mock('@/api/orders', () => {
  const orders = [
    {
      id: 1,
      order_no: 'ORD202607060001',
      user_id: 1001,
      exhibition_id: 1,
      slot_id: 1,
      total_amount: 200.0,
      paid_amount: 200.0,
      refund_amount: 0,
      order_status: 'PAID',
      payment_method: 'WECHAT',
      transaction_id: 'TXN001',
      paid_time: '2026-07-06 10:00:00',
      remark: null,
      create_time: '2026-07-06 09:30:00',
    },
    {
      id: 2,
      order_no: 'ORD202607060002',
      user_id: 1002,
      exhibition_id: 1,
      slot_id: 2,
      total_amount: 100.0,
      paid_amount: 0,
      refund_amount: 0,
      order_status: 'UNPAID',
      payment_method: null,
      transaction_id: null,
      paid_time: null,
      remark: '测试订单',
      create_time: '2026-07-06 10:00:00',
    },
  ]
  return {
    getOrders: vi.fn().mockResolvedValue({
      code: 200,
      message: 'success',
      success: true,
      data: {
        total: 2,
        page_num: 1,
        page_size: 10,
        records: orders,
      },
    }),
    getOrder: vi.fn().mockResolvedValue({ code: 200, data: orders[0] }),
    createOrder: vi.fn().mockResolvedValue({ code: 200, data: orders[0] }),
    payOrder: vi.fn().mockResolvedValue({ code: 200, data: orders[0] }),
    refundOrder: vi.fn().mockResolvedValue({ code: 200, data: orders[0] }),
    onsiteOrder: vi.fn().mockResolvedValue({ code: 200, data: orders[0] }),
    getReconciliation: vi.fn().mockResolvedValue({ code: 200, data: null }),
  }
})

vi.mock('@/api/tickets', () => ({
  getTicketsByOrder: vi.fn().mockResolvedValue({ code: 200, data: [] }),
}))

describe('OrderListPage', () => {
  it('should render order table with data', async () => {
    render(
      <MemoryRouter>
        <OrderListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('ORD202607060001')).toBeDefined()
    })
    expect(screen.getByText('ORD202607060002')).toBeDefined()
    expect(screen.getByText('¥200.00')).toBeDefined()
    expect(screen.getByText('¥100.00')).toBeDefined()
  })

  it('should render search bar and action buttons', async () => {
    const { container } = render(
      <MemoryRouter>
        <OrderListPage />
      </MemoryRouter>,
    )
    // Wait for table data to load
    await screen.findByText('ORD202607060001')
    // Check search and action buttons exist in rendered DOM
    expect(container.textContent).toContain('查 询')
    expect(container.textContent).toContain('重 置')
    expect(container.textContent).toContain('创建订单')
    expect(container.textContent).toContain('现场售票')
    expect(container.textContent).toContain('对账报表')
  })

  it('should render status tags', async () => {
    render(
      <MemoryRouter>
        <OrderListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('已支付')).toBeDefined()
      expect(screen.getByText('未支付')).toBeDefined()
    })
  })

  it('should render action buttons in table rows', async () => {
    render(
      <MemoryRouter>
        <OrderListPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getAllByText('详情').length).toBeGreaterThanOrEqual(1)
    })
    await waitFor(() => {
      expect(screen.getAllByText('删除').length).toBeGreaterThanOrEqual(1)
    })
  })
})
