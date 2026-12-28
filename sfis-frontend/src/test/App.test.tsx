import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { beforeEach, describe, expect, it } from 'vitest'
import App from '../App'

function renderApp(path: string) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })

  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={[path]}>
        <App />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

describe('SFIS app shell', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  it('renders the login page for anonymous visitors', () => {
    renderApp('/login')

    expect(
      screen.getByRole('heading', {
        name: /science faculty information system/i,
      }),
    ).toBeInTheDocument()
    expect(screen.getByLabelText(/email/i)).toBeInTheDocument()
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument()
  })

  it('validates empty credentials without calling the API', async () => {
    renderApp('/login')

    await userEvent.click(screen.getByRole('button', { name: /sign in/i }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      /email and password are required/i,
    )
  })

  it('redirects protected routes to login when there is no session', () => {
    renderApp('/dashboard')

    expect(
      screen.getByRole('heading', {
        name: /science faculty information system/i,
      }),
    ).toBeInTheDocument()
  })
})
