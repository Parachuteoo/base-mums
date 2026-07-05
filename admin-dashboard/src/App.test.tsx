import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import { createMemoryRouter } from 'react-router-dom'
import { routes } from '@/router'
import App from './App'

describe('App', () => {
  it('should render login page for unauthenticated users at /', async () => {
    const testRouter = createMemoryRouter(routes, {
      initialEntries: ['/'],
    })
    render(<App router={testRouter} />)
    // Should redirect to login
    expect(await screen.findByText(/登录/)).toBeDefined()
  })
})
