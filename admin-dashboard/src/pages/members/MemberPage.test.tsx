import { describe, it, expect, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import MemberPage from './MemberPage'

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

vi.mock('@/api/members', () => ({
  getMyMember: vi.fn().mockResolvedValue({
    code: 200,
    data: [
      {
        id: 1,
        user_id: 1001,
        level: 'GOLD',
        total_points: 500,
        available_points: 300,
        member_card_no: 'CARD001',
        card_expire_at: '2027-07-06',
      },
      {
        id: 2,
        user_id: 1002,
        level: 'BRONZE',
        total_points: 100,
        available_points: 50,
        member_card_no: null,
        card_expire_at: null,
      },
    ],
  }),
  getPointRecords: vi.fn().mockResolvedValue({ code: 200, data: [] }),
  buyCard: vi.fn().mockResolvedValue({ code: 200 }),
}))

describe('MemberPage', () => {
  it('should render member table with level tags', async () => {
    render(
      <MemoryRouter>
        <MemberPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('1001')).toBeDefined()
    })
    expect(screen.getByText('GOLD')).toBeDefined()
    expect(screen.getByText('BRONZE')).toBeDefined()
    expect(screen.getByText('500')).toBeDefined()
    expect(screen.getByText('300')).toBeDefined()
    expect(screen.getByText('CARD001')).toBeDefined()
  })

  it('should render purchase card button', async () => {
    render(
      <MemoryRouter>
        <MemberPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('购买会员卡')).toBeDefined()
    })
  })

  it('should render member data in table', async () => {
    render(
      <MemoryRouter>
        <MemberPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('购买会员卡')).toBeDefined()
    })
    expect(screen.getByText('1001')).toBeDefined()
    expect(screen.getByText('1002')).toBeDefined()
  })
})
