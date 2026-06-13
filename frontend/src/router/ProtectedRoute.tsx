import { type ReactNode } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { Rol } from '../types'

interface ProtectedRouteProps {
  allowedRoles: Rol[]
  children: ReactNode
}

export function ProtectedRoute({ allowedRoles, children }: ProtectedRouteProps) {
  const { usuario } = useAuth()

  if (!usuario) return <Navigate to="/login" replace />

  if (!allowedRoles.includes(usuario.rol)) {
    const home = usuario.rol === Rol.COACH ? '/gestion' : '/pizarra'
    return <Navigate to={home} replace />
  }

  return <>{children}</>
}
