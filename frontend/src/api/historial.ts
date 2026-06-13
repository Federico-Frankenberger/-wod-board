import { apiClient } from './client'
import type { HistorialItem } from '../types/historial'

export async function obtenerHistorial(): Promise<HistorialItem[]> {
  const { data } = await apiClient.get<HistorialItem[]>('/api/usuarios/historial')
  return data
}
