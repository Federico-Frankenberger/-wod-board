import { createContext, useState, useEffect, type ReactNode } from 'react'
import { setLogoutFn } from '../api/client'
import { loginApi, registroApi } from '../api/auth'
import { type Usuario, type AuthResponse, type LoginRequest, type RegistroRequest } from '../types'

export interface AuthContextType {
  usuario: Usuario | null
  token: string | null
  login: (response: AuthResponse) => void
  logout: () => void
  loginWithCredentials: (req: LoginRequest) => Promise<void>
  registro: (req: RegistroRequest) => Promise<AuthResponse>
}

export const AuthContext = createContext<AuthContextType | null>(null)

function decodePayload(token: string): Usuario | null {
  try {
    const payload = JSON.parse(atob(token.split('.')[1])) as { id: number; sub: string; rol: string; nombre?: string }
    return { id: payload.id, nombre: payload.nombre ?? payload.sub, email: payload.sub, rol: payload.rol as Usuario['rol'] }
  } catch {
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('token'))
  const [usuario, setUsuario] = useState<Usuario | null>(() => {
    const saved = localStorage.getItem('token')
    return saved ? decodePayload(saved) : null
  })

  const login = (response: AuthResponse) => {
    localStorage.setItem('token', response.token)
    setToken(response.token)
    setUsuario(response.usuario)
  }

  const logout = () => {
    localStorage.removeItem('token')
    setToken(null)
    setUsuario(null)
  }

  const loginWithCredentials = async (req: LoginRequest) => {
    const response = await loginApi(req)
    login(response)
  }

  const registro = async (req: RegistroRequest): Promise<AuthResponse> => {
    const response = await registroApi(req)
    login(response)
    return response
  }

  useEffect(() => {
    setLogoutFn(logout)
  }, [])

  return (
    <AuthContext.Provider value={{ usuario, token, login, logout, loginWithCredentials, registro }}>
      {children}
    </AuthContext.Provider>
  )
}
