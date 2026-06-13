import { render, screen, waitFor } from '@testing-library/react'
import { describe, it, expect, vi, beforeEach } from 'vitest'
import LeaderboardPage from '../LeaderboardPage'
import * as leaderboardApi from '../../api/leaderboard'
import { EstadoEjecucion, Escala } from '../../types/pizarra'
import type { LeaderboardItem } from '../../types/leaderboard'

vi.mock('../../api/leaderboard')

const mockItems: LeaderboardItem[] = [
  { posicion: 1, nombre: 'Ana', escala: Escala.RX, duracionSegundos: 180, estado: EstadoEjecucion.COMPLETADO, completadoEn: '2025-01-01T10:00:00' },
  { posicion: 2, nombre: 'Beto', escala: Escala.RX, duracionSegundos: 240, estado: EstadoEjecucion.COMPLETADO, completadoEn: '2025-01-01T10:05:00' },
  { posicion: null, nombre: 'Carlos', escala: Escala.SCALED, duracionSegundos: 60, estado: EstadoEjecucion.ABANDONADO, completadoEn: '2025-01-01T09:00:00' },
]

describe('LeaderboardPage', () => {
  beforeEach(() => {
    vi.mocked(leaderboardApi.obtenerLeaderboard).mockResolvedValue(mockItems)
  })

  it('muestra el titulo de la pagina', async () => {
    render(<LeaderboardPage />)
    expect(screen.getByText('Ranking del WOD')).toBeInTheDocument()
  })

  it('muestra los nombres de los atletas completados', async () => {
    render(<LeaderboardPage />)
    await waitFor(() => {
      expect(screen.getByText('Ana')).toBeInTheDocument()
      expect(screen.getByText('Beto')).toBeInTheDocument()
    })
  })

  it('muestra medallas para los primeros puestos', async () => {
    render(<LeaderboardPage />)
    await waitFor(() => {
      expect(screen.getByText('🥇')).toBeInTheDocument()
      expect(screen.getByText('🥈')).toBeInTheDocument()
    })
  })

  it('muestra tiempo formateado en MM:SS', async () => {
    render(<LeaderboardPage />)
    await waitFor(() => {
      expect(screen.getByText('03:00')).toBeInTheDocument() // 180s
      expect(screen.getByText('04:00')).toBeInTheDocument() // 240s
    })
  })

  it('muestra seccion de abandonados', async () => {
    render(<LeaderboardPage />)
    await waitFor(() => {
      expect(screen.getByText('Abandonados')).toBeInTheDocument()
      expect(screen.getByText('Carlos')).toBeInTheDocument()
    })
  })

  it('muestra mensaje cuando no hay datos', async () => {
    vi.mocked(leaderboardApi.obtenerLeaderboard).mockResolvedValue([])
    render(<LeaderboardPage />)
    await waitFor(() => {
      expect(screen.getByText(/no hay registros/i)).toBeInTheDocument()
    })
  })

  it('tiene filtros de fecha y categoria', () => {
    render(<LeaderboardPage />)
    expect(screen.getByLabelText(/fecha/i)).toBeInTheDocument()
    expect(screen.getByLabelText(/categoría/i)).toBeInTheDocument()
  })
})
