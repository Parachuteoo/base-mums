import { describe, it, expect, vi } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import CouponPage from './CouponPage'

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

vi.mock('@/api/coupons', () => ({
  getCouponTemplates: vi.fn().mockResolvedValue({
    code: 200,
    data: [
      {
        id: 1,
        name: '满100减20',
        type: 'FULL_REDUCTION',
        discount_value: 20,
        min_amount: 100,
        total_quantity: 100,
        points_required: 50,
        description: '满100元减20元',
      },
      {
        id: 2,
        name: '9折券',
        type: 'DISCOUNT',
        discount_value: 0.9,
        min_amount: 50,
        total_quantity: 200,
        points_required: 30,
        description: null,
      },
    ],
  }),
  createCouponTemplate: vi.fn().mockResolvedValue({ code: 200 }),
}))

describe('CouponPage', () => {
  it('should render coupon template table', async () => {
    render(
      <MemoryRouter>
        <CouponPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('满100减20')).toBeDefined()
    })
    expect(screen.getByText('9折券')).toBeDefined()
    expect(screen.getByText('FULL_REDUCTION')).toBeDefined()
    expect(screen.getByText('DISCOUNT')).toBeDefined()
  })

  it('should render create template button', async () => {
    render(
      <MemoryRouter>
        <CouponPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('创建模板')).toBeDefined()
    })
  })
})
