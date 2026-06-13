import type { TipoWod } from './wod'
import type { Escala, EstadoEjecucion } from './pizarra'

export interface HistorialItem {
  wodId: number
  nombreWod: string
  tipoWod: TipoWod
  fechaWod: string
  completadoEn: string
  escala: Escala
  nota?: string
  duracionSegundos?: number
  estado?: EstadoEjecucion
}
