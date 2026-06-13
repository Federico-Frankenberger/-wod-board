import { render, screen } from '@testing-library/react'
import { describe, it, expect } from 'vitest'
import StatsDashboard from '../StatsDashboard'
import type { StatsData } from '../../types/stats'

const statsConDatos: StatsData = {
  totalWodsCreados: 7,
  totalCompletados: 12,
  tasaParticipacionPromedio: 75.5,
  atletaMasActivo: 'Ana',
  wodMasPopular: 'Grace',
}

const statsVacio: StatsData = {
  totalWodsCreados: 0,
  totalCompletados: 0,
  tasaParticipacionPromedio: 0,
}

describe('StatsDashboard', () => {
  it('renderiza totalWodsCreados y tasa con %', () => {
    render(<StatsDashboard stats={statsConDatos} />)
    expect(screen.getByText('7')).toBeInTheDocument()
    expect(screen.getByText(/75\.5\s*%/)).toBeInTheDocument()
  })

  it('null o undefined se muestra como Sin datos', () => {
    render(<StatsDashboard stats={statsVacio} />)
    const sinDatos = screen.getAllByText('Sin datos')
    expect(sinDatos.length).toBeGreaterThanOrEqual(2)
  })

  it('renderiza nombres cuando existen', () => {
    render(<StatsDashboard stats={statsConDatos} />)
    expect(screen.getByText('Ana')).toBeInTheDocument()
    expect(screen.getByText('Grace')).toBeInTheDocument()
  })
})
