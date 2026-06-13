import { render, screen, act } from '@testing-library/react'
import { describe, it, expect, beforeEach, vi } from 'vitest'
import { AuthProvider, AuthContext } from '../AuthContext'
import { useContext } from 'react'
import { Rol } from '../../types'
import type { AuthResponse } from '../../types'

const mockToken =
  'eyJhbGciOiJIUzI1NiJ9.' +
  btoa(JSON.stringify({ sub: 'ana@box.com', rol: 'ATLETA', id: 2 })) +
  '.signature'

const mockAuthResponse: AuthResponse = {
  token: mockToken,
  usuario: { id: 2, nombre: 'Ana', email: 'ana@box.com', rol: Rol.ATLETA },
}

function TestConsumer() {
  const ctx = useContext(AuthContext)
  if (!ctx) return <div>no context</div>
  return (
    <div>
      <span data-testid="usuario">{ctx.usuario ? ctx.usuario.email : 'null'}</span>
      <span data-testid="token">{ctx.token ?? 'null'}</span>
      <button onClick={() => ctx.login(mockAuthResponse)}>login</button>
      <button onClick={() => ctx.logout()}>logout</button>
    </div>
  )
}

describe('AuthContext', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.restoreAllMocks()
  })

  it('inicia sin usuario ni token', () => {
    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    )
    expect(screen.getByTestId('usuario').textContent).toBe('null')
    expect(screen.getByTestId('token').textContent).toBe('null')
  })

  it('login setea usuario y token en estado y localStorage', async () => {
    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    )
    await act(async () => {
      screen.getByRole('button', { name: 'login' }).click()
    })
    expect(screen.getByTestId('usuario').textContent).toBe('ana@box.com')
    expect(screen.getByTestId('token').textContent).toBe(mockToken)
    expect(localStorage.getItem('token')).toBe(mockToken)
  })

  it('logout limpia usuario, token y localStorage', async () => {
    localStorage.setItem('token', mockToken)
    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    )
    await act(async () => {
      screen.getByRole('button', { name: 'logout' }).click()
    })
    expect(screen.getByTestId('usuario').textContent).toBe('null')
    expect(screen.getByTestId('token').textContent).toBe('null')
    expect(localStorage.getItem('token')).toBeNull()
  })

  it('restaura sesión desde localStorage al montar', () => {
    localStorage.setItem('token', mockToken)
    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    )
    expect(screen.getByTestId('usuario').textContent).toBe('ana@box.com')
    expect(screen.getByTestId('token').textContent).toBe(mockToken)
  })
})
