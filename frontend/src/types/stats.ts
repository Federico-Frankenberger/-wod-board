export interface StatsData {
  totalWodsCreados: number
  totalCompletados: number
  tasaParticipacionPromedio: number
  atletaMasActivo?: string
  wodMasPopular?: string
}

export interface WodStatDetalle {
  id: number
  nombre: string
  fecha: string
  tipo: string
  totalCompletados: number
  cantidadRX: number
  cantidadScaled: number
}
