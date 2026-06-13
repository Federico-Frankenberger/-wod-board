import type { BloqueWod, TipoWod, WodSummary } from './wod'

export const Escala = {
  RX: 'RX',
  SCALED: 'SCALED',
  ROOKIE: 'ROOKIE',
} as const

export type Escala = (typeof Escala)[keyof typeof Escala]

export const EstadoEjecucion = {
  COMPLETADO: 'COMPLETADO',
  ABANDONADO: 'ABANDONADO',
} as const

export type EstadoEjecucion = (typeof EstadoEjecucion)[keyof typeof EstadoEjecucion]

export interface WodHoy {
  id: number
  nombre: string
  descripcion: string
  diaSemana: string
  fecha: string
  tipo: TipoWod
  completadoPorMi: boolean
  estadoMiEjecucion?: EstadoEjecucion
  duracionMiEjecucion?: number
  bloques: BloqueWod[]
}

export interface CompletarRequest {
  escala: Escala
  nota?: string
  duracionSegundos?: number
  estado?: EstadoEjecucion
}

export interface WodCompletado {
  id: number
  wodId: number
  usuarioId: number
  completadoEn: string
  escala: Escala
  nota?: string
}

export interface SemanaItem {
  fecha: string
  diaSemana: string
  wod: WodSummary | null
}

export interface AsistenciaItem {
  nombre: string
  email: string
  completadoEn: string
  escala: Escala
}

export interface RachaData {
  rachaActual: number
  rachaMaxima: number
  fechaInicioRachaActual?: string
}
