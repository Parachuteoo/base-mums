import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import FilePage from './FilePage'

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
  uploadFile: vi.fn().mockResolvedValue({ code: 200, data: { id: 1, original_name: 'test.jpg', file_path: '/uploads/test.jpg', file_size: 102400, create_time: '2026-07-06 12:00:00' } }),
}))

describe('FilePage', () => {
  it('should render upload button', () => {
    render(
      <MemoryRouter>
        <FilePage />
      </MemoryRouter>,
    )
    expect(screen.getByText('上传文件')).toBeDefined()
  })

  it('should render table columns', () => {
    render(
      <MemoryRouter>
        <FilePage />
      </MemoryRouter>,
    )
    expect(screen.getByText('文件名')).toBeDefined()
    expect(screen.getByText('路径')).toBeDefined()
    expect(screen.getByText('大小')).toBeDefined()
    expect(screen.getByText('上传时间')).toBeDefined()
  })
})
