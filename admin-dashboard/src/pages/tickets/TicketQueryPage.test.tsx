import { describe, it, expect, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import TicketQueryPage from './TicketQueryPage'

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

vi.mock('@/api/tickets', () => ({
  getMyTickets: vi.fn().mockResolvedValue({
    code: 200,
    data: [
      {
        id: 1,
        ticket_no: 'TKT001',
        order_no: 'ORD001',
        ticket_type: '成人票',
        verify_status: 'UNUSED',
        verify_time: null,
        create_time: '2026-07-01 12:00:00',
      },
      {
        id: 2,
        ticket_no: 'TKT002',
        order_no: 'ORD001',
        ticket_type: '儿童票',
        verify_status: 'USED',
        verify_time: '2026-07-02 10:00:00',
        create_time: '2026-07-01 12:00:00',
      },
      {
        id: 3,
        ticket_no: 'TKT003',
        order_no: 'ORD002',
        ticket_type: '成人票',
        verify_status: 'REFUNDED',
        verify_time: null,
        create_time: '2026-07-03 14:00:00',
      },
    ],
  }),
  getTicketsByOrder: vi.fn().mockResolvedValue({
    code: 200,
    data: [],
  }),
}))

describe('TicketQueryPage', () => {
  it('should render ticket table with data', async () => {
    render(
      <MemoryRouter>
        <TicketQueryPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('TKT001')).toBeDefined()
    })
    expect(screen.getByText('TKT002')).toBeDefined()
    expect(screen.getByText('TKT003')).toBeDefined()
  })

  it('should render search input', async () => {
    render(
      <MemoryRouter>
        <TicketQueryPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      const searchInput = screen.getByPlaceholderText('搜索订单号')
      expect(searchInput).toBeDefined()
    })
  })
})
