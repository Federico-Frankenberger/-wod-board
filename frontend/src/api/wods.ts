import { apiClient } from './client'
import type { Wod, WodRequest, WodSummary } from '../types/wod'

export async function listarWods(): Promise<WodSummary[]> {
  const { data } = await apiClient.get<WodSummary[]>('/api/wods')
  return data
}

export async function obtenerWod(id: number): Promise<Wod> {
  const { data } = await apiClient.get<Wod>(`/api/wods/${id}`)
  return data
}

export async function crearWod(req: WodRequest): Promise<Wod> {
  const { data } = await apiClient.post<Wod>('/api/wods', req)
  return data
}

export async function actualizarWod(id: number, req: WodRequest): Promise<Wod> {
  const { data } = await apiClient.put<Wod>(`/api/wods/${id}`, req)
  return data
}

export async function eliminarWod(id: number): Promise<void> {
  await apiClient.delete(`/api/wods/${id}`)
}
