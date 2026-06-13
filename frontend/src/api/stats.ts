import { apiClient } from './client'
import type { StatsData, WodStatDetalle } from '../types/stats'

export async function obtenerStats(): Promise<StatsData> {
  const { data } = await apiClient.get<StatsData>('/api/stats/resumen')
  return data
}

export async function obtenerStatsPorWod(): Promise<WodStatDetalle[]> {
  const { data } = await apiClient.get<WodStatDetalle[]>('/api/stats/por-wod')
  return data
}
