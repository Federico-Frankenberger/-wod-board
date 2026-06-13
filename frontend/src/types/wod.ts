export const TipoWod = {
  AMRAP: 'AMRAP',
  EMOM: 'EMOM',
  FOR_TIME: 'FOR_TIME',
  CHIPPER: 'CHIPPER',
  TABATA: 'TABATA',
  OTRO: 'OTRO',
} as const

export type TipoWod = (typeof TipoWod)[keyof typeof TipoWod]

export interface BloqueWod {
  id: number
  orden: number
  nombre: string
  tipo?: TipoWod
  descripcion: string
  observaciones?: string
  duracion?: string
}

export interface BloqueWodRequest {
  nombre: string
  tipo?: TipoWod | ''
  descripcion: string
  observaciones?: string
  duracion?: string
}

export interface WodSummary {
  id: number
  nombre: string
  diaSemana: string
  fecha: string
  tipo: TipoWod
  tiposBloques?: TipoWod[]
}

export interface Wod extends WodSummary {
  descripcion: string
  bloques: BloqueWod[]
}

export interface WodRequest {
  nombre: string
  descripcion?: string
  diaSemana: string
  fecha: string
  tipo: TipoWod
  bloques?: BloqueWodRequest[]
}
