import type { Escala, EstadoEjecucion } from './pizarra'

export interface LeaderboardItem {
  posicion: number | null
  nombre: string
  escala: Escala
  duracionSegundos: number | null
  estado: EstadoEjecucion
  completadoEn: string
  nota?: string
}

export interface RankingMensualItem {
  posicion: number
  nombre: string
  escala: Escala
  puntos: number
  wodsCompletados: number
  promedioDuracionSegundos: number | null
}
