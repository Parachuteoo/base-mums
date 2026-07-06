import { describe, it, expect, vi } from 'vitest'
import { render, screen, waitFor, fireEvent } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import VerifyRecordPage from './VerifyRecordPage'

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

vi.mock('@/api/exhibitions', () => ({
  getPublishedExhibitions: vi.fn().mockResolvedValue({
    code: 200,
    data: [
      { id: 1, exhibition_name: '梵高艺术展', status: 1 },
      { id: 2, exhibition_name: '莫奈印象展', status: 1 },
    ],
  }),
}))

vi.mock('@/api/verification', () => ({
  getOccupancy: vi.fn().mockResolvedValue({
    code: 200,
    data: { exhibition_id: 1, current_count: 128, max_capacity: 300 },
  }),
}))

describe('VerifyRecordPage', () => {
  it('should render exhibition selector label', async () => {
    render(
      <MemoryRouter>
        <VerifyRecordPage />
      </MemoryRouter>,
    )
    await waitFor(() => {
      expect(screen.getByText('选择展览')).toBeDefined()
    })
  })

  it('should show occupancy data when exhibition selected', async () => {
    const { getOccupancy } = await import('@/api/verification')
    render(
      <MemoryRouter>
        <VerifyRecordPage />
      </MemoryRouter>,
    )

    // Open the dropdown by clicking the select combobox
    await waitFor(() => {
      const combobox = screen.getByRole('combobox')
      expect(combobox).toBeDefined()
      fireEvent.mouseDown(combobox)
    })

    // Wait for dropdown option to appear
    await waitFor(() => {
      expect(screen.getByText('梵高艺术展')).toBeDefined()
    })

    // Click the option to select it
    const option = screen.getByText('梵高艺术展')
    fireEvent.click(option)

    await waitFor(() => {
      expect(getOccupancy).toHaveBeenCalledWith(1)
    })

    await waitFor(() => {
      expect(screen.getByText('128 / 300')).toBeDefined()
    })
  })
})
