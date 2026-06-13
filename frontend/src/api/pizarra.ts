import axios from 'axios'
import { apiClient } from './client'
import type { WodHoy, CompletarRequest, WodCompletado, SemanaItem, AsistenciaItem, RachaData } from '../types/pizarra'

export async function obtenerWodHoy(): Promise<WodHoy | null> {
  try {
    const { data } = await apiClient.get<WodHoy>('/api/wods/hoy')
    return data
  } catch (err: unknown) {
    if (axios.isAxiosError(err) && err.response?.status === 204) return null
    throw err
  }
}

export async function completarWod(id: number, req: CompletarRequest): Promise<WodCompletado> {
  const { data } = await apiClient.post<WodCompletado>(`/api/wods/${id}/completar`, req)
  return data
}

export async function obtenerSemana(fecha?: string): Promise<SemanaItem[]> {
  const params = fecha ? { fecha } : {}
  const { data } = await apiClient.get<SemanaItem[]>('/api/wods/semana', { params })
  return data
}

export async function obtenerAsistencia(wodId: number): Promise<AsistenciaItem[]> {
  const { data } = await apiClient.get<AsistenciaItem[]>(`/api/wods/${wodId}/asistencia`)
  return data
}

export async function resetearWod(id: number): Promise<void> {
  await apiClient.post(`/api/wods/${id}/resetear`)
}

export async function obtenerRacha(): Promise<RachaData> {
  const { data } = await apiClient.get<RachaData>('/api/usuarios/racha')
  return data
}
