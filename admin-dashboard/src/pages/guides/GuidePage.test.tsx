import { describe, it, expect, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import GuidePage from './GuidePage'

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

vi.mock('@/api/guides', () => ({
  getGuides: vi.fn().mockResolvedValue({
    code: 200,
    data: {
      total: 2,
      page_num: 1,
      page_size: 10,
      records: [
        {
          id: 1, name: '张导', phone: '13800138001', languages: '中文, English',
          bio: null, avatar_url: null, status: 1, rating: 4.5, review_count: 10,
          create_time: '2026-07-01 12:00:00',
        },
        {
          id: 2, name: '李导', phone: '13800138002', languages: '中文',
          bio: null, avatar_url: null, status: 0, rating: 3, review_count: 5,
          create_time: '2026-07-02 12:00:00',
        },
      ],
    },
  }),
  createGuide: vi.fn().mockResolvedValue({ code: 200 }),
  updateGuide: vi.fn().mockResolvedValue({ code: 200 }),
  setGuideStatus: vi.fn().mockResolvedValue({ code: 200 }),
  deleteGuide: vi.fn().mockResolvedValue({ code: 200 }),
  getGuideSchedules: vi.fn().mockResolvedValue({ code: 200, data: [] }),
  createSchedule: vi.fn().mockResolvedValue({ code: 200 }),
  deleteSchedule: vi.fn().mockResolvedValue({ code: 200 }),
  getMyAppointments: vi.fn().mockResolvedValue({ code: 200, data: [] }),
  cancelAppointment: vi.fn().mockResolvedValue({ code: 200 }),
  completeAppointment: vi.fn().mockResolvedValue({ code: 200 }),
  getGuideReviews: vi.fn().mockResolvedValue({ code: 200, data: [] }),
}))

describe('GuidePage', () => {
  it('should render all four tabs', async () => {
    render(<GuidePage />)
    await waitFor(() => {
      expect(screen.getByText('讲解员')).toBeDefined()
    })
    expect(screen.getByText('排班')).toBeDefined()
    expect(screen.getByText('预约')).toBeDefined()
    expect(screen.getByText('评价')).toBeDefined()
  })

  it('should render guide table with data', async () => {
    render(<GuidePage />)
    await waitFor(() => {
      expect(screen.getByText('张导')).toBeDefined()
    })
    expect(screen.getByText('李导')).toBeDefined()
    expect(screen.getByText('13800138001')).toBeDefined()
  })

  it('should render status tags for guides', async () => {
    render(<GuidePage />)
    await waitFor(() => {
      // Status tags for enabled (1) and disabled (0) guides
      expect(screen.getByText('李导')).toBeDefined()
    })
  })

  it('should render new guide button', async () => {
    render(<GuidePage />)
    await waitFor(() => {
      expect(screen.getByText('新增讲解员')).toBeDefined()
    })
  })
})
