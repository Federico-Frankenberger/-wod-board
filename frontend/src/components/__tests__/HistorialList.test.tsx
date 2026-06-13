import { render, screen } from '@testing-library/react'
import { describe, it, expect } from 'vitest'
import HistorialList from '../HistorialList'
import type { HistorialItem } from '../../types/historial'
import { TipoWod } from '../../types/wod'
import { Escala } from '../../types/pizarra'

const items: HistorialItem[] = [
  {
    wodId: 1,
    nombreWod: 'Grace',
    tipoWod: TipoWod.FOR_TIME,
    fechaWod: '2026-06-10',
    completadoEn: '2026-06-10T10:00:00',
    escala: Escala.RX,
    nota: 'Bien!',
  },
]

describe('HistorialList', () => {
  it('renderiza nombre del WOD y badge RX', () => {
    render(<HistorialList items={items} />)
    expect(screen.getByText('Grace')).toBeInTheDocument()
    expect(screen.getByText('RX')).toBeInTheDocument()
  })

  it('lista vacía no muestra ítems', () => {
    render(<HistorialList items={[]} />)
    expect(screen.queryByText('Grace')).toBeNull()
  })
})
