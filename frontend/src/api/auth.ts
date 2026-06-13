import { apiClient } from './client'
import type { AuthResponse, LoginRequest, RegistroRequest } from '../types'

export async function loginApi(req: LoginRequest): Promise<AuthResponse> {
  const { data } = await apiClient.post<AuthResponse>('/api/auth/login', req)
  return data
}

export async function registroApi(req: RegistroRequest): Promise<AuthResponse> {
  const { data } = await apiClient.post<AuthResponse>('/api/auth/registro', req)
  return data
}
