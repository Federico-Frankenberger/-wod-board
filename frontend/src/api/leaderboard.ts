import { apiClient } from './client'
import type { LeaderboardItem, RankingMensualItem } from '../types/leaderboard'
import type { Escala } from '../types/pizarra'

export async function obtenerLeaderboard(fecha?: string, escala?: Escala): Promise<LeaderboardItem[]> {
  const params: Record<string, string> = {}
  if (fecha) params.fecha = fecha
  if (escala) params.escala = escala
  const { data } = await apiClient.get<LeaderboardItem[]>('/api/leaderboard/diario', { params })
  return data
}

export async function obtenerRankingMensual(anio: number, mes: number, escala?: Escala): Promise<RankingMensualItem[]> {
  const params: Record<string, string | number> = { anio, mes }
  if (escala) params.escala = escala
  const { data } = await apiClient.get<RankingMensualItem[]>('/api/leaderboard/mensual', { params })
  return data
}
