import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import DashboardV2Page from './DashboardV2Page'

// Ant Design components need matchMedia in jsdom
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

// Mock echarts-for-react — replace chart with a simple placeholder element
vi.mock('echarts-for-react', () => ({
  default: () => <div data-testid="chart" />,
}))

describe('DashboardV2Page', () => {
  const MockWebSocket = vi.fn()

  beforeEach(() => {
    MockWebSocket.mockReset()
    MockWebSocket.mockImplementation(() => ({
      close: vi.fn(),
      send: vi.fn(),
      onmessage: null,
      onerror: null,
      onopen: null,
    }))
    // Mock WebSocket globally so the page doesn't actually connect
    vi.stubGlobal('WebSocket', MockWebSocket)
  })

  it('should render KPI card titles', async () => {
    render(
      <MemoryRouter>
        <DashboardV2Page />
      </MemoryRouter>,
    )

    // Wait for the Statistic content to render (async due to useEffect)
    await waitFor(() => {
      expect(screen.getByText('今日访客')).toBeDefined()
    })
    expect(screen.getByText('今日收入')).toBeDefined()
    expect(screen.getByText('在馆人数')).toBeDefined()
    expect(screen.getByText('展览总数')).toBeDefined()
  })

  it('should render KPI statistic values', async () => {
    render(
      <MemoryRouter>
        <DashboardV2Page />
      </MemoryRouter>,
    )

    await waitFor(() => {
      expect(screen.getByText('1,256')).toBeDefined()
    })
    // Ant Design splits 35,800.00 into integer "35,800" and decimal ".00"
    expect(screen.getByText('35,800')).toBeDefined()
    expect(screen.getByText('.00')).toBeDefined()
    // occupancy starts at 0, exhibitionCount starts at 8
    expect(screen.getByText('0')).toBeDefined()
    expect(screen.getByText('8')).toBeDefined()
  })

  it('should render three charts (line, pie, bar)', async () => {
    render(
      <MemoryRouter>
        <DashboardV2Page />
      </MemoryRouter>,
    )

    await waitFor(() => {
      const charts = screen.getAllByTestId('chart')
      expect(charts).toHaveLength(3)
    })
  })

  it('should open WebSocket connection on mount', () => {
    render(
      <MemoryRouter>
        <DashboardV2Page />
      </MemoryRouter>,
    )

    expect(MockWebSocket).toHaveBeenCalledTimes(1)
    expect(MockWebSocket).toHaveBeenCalledWith(
      'ws://localhost:8088/api/dashboard/ws',
    )
  })

  it('should render chart card titles', async () => {
    render(
      <MemoryRouter>
        <DashboardV2Page />
      </MemoryRouter>,
    )

    await waitFor(() => {
      expect(screen.getByText('营收趋势')).toBeDefined()
    })
    expect(screen.getByText('票种分布')).toBeDefined()
    expect(screen.getByText('核销率')).toBeDefined()
  })
})
