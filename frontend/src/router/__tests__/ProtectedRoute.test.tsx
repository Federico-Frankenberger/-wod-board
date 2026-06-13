import { render, screen } from '@testing-library/react'
import { describe, it, expect, beforeEach } from 'vitest'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import { AuthContext, type AuthContextType } from '../../context/AuthContext'
import { ProtectedRoute } from '../ProtectedRoute'
import { Rol, type Usuario } from '../../types'

const atletaUsuario: Usuario = { id: 2, nombre: 'Ana', email: 'ana@box.com', rol: Rol.ATLETA }
const coachUsuario: Usuario = { id: 1, nombre: 'Carlos', email: 'coach@box.com', rol: Rol.COACH }

function renderWithAuth(usuario: Usuario | null, token: string | null, route: string) {
  const ctx: AuthContextType = {
    usuario,
    token,
    login: () => undefined,
    logout: () => undefined,
    loginWithCredentials: async () => undefined,
    registro: async () => ({ token: 'x', usuario: atletaUsuario }),
  }
  return render(
    <AuthContext.Provider value={ctx}>
      <MemoryRouter initialEntries={[route]}>
        <Routes>
          <Route path="/login" element={<div>login-page</div>} />
          <Route path="/pizarra" element={<div>pizarra-page</div>} />
          <Route path="/gestion" element={<div>gestion-page</div>} />
          <Route
            path="/protected"
            element={
              <ProtectedRoute allowedRoles={[Rol.COACH]}>
                <div>protected-content</div>
              </ProtectedRoute>
            }
          />
          <Route
            path="/atleta-only"
            element={
              <ProtectedRoute allowedRoles={[Rol.ATLETA]}>
                <div>atleta-content</div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </MemoryRouter>
    </AuthContext.Provider>
  )
}

describe('ProtectedRoute', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  it('redirige a /login si no hay usuario', () => {
    renderWithAuth(null, null, '/protected')
    expect(screen.getByText('login-page')).toBeInTheDocument()
  })

  it('redirige a /pizarra si ATLETA accede a ruta de COACH', () => {
    renderWithAuth(atletaUsuario, 'tok', '/protected')
    expect(screen.getByText('pizarra-page')).toBeInTheDocument()
  })

  it('redirige a /gestion si COACH accede a ruta de ATLETA', () => {
    renderWithAuth(coachUsuario, 'tok', '/atleta-only')
    expect(screen.getByText('gestion-page')).toBeInTheDocument()
  })

  it('renderiza children si rol es correcto', () => {
    renderWithAuth(coachUsuario, 'tok', '/protected')
    expect(screen.getByText('protected-content')).toBeInTheDocument()
  })
})
