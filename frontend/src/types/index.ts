export const Rol = {
  COACH: 'COACH',
  ATLETA: 'ATLETA',
} as const

export type Rol = (typeof Rol)[keyof typeof Rol]

export interface Usuario {
  id: number
  nombre: string
  email: string
  rol: Rol
}

export interface AuthResponse {
  token: string
  usuario: Usuario
}

export interface LoginRequest {
  email: string
  password: string
}

export interface RegistroRequest {
  nombre: string
  email: string
  password: string
  rol: Rol
}
