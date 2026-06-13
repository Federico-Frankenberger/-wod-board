import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, it, expect, vi } from 'vitest'
import WodCard from '../WodCard'
import { TipoWod, type WodSummary } from '../../types/wod'

const wod: WodSummary = {
  id: 1,
  nombre: 'Grace',
  diaSemana: 'Lunes',
  fecha: '2026-06-12',
  tipo: TipoWod.FOR_TIME,
}

describe('WodCard', () => {
  it('renderiza nombre, fecha y tipo', () => {
    render(<WodCard wod={wod} />)
    expect(screen.getByText('Grace')).toBeInTheDocument()
    expect(screen.getByText('2026-06-12')).toBeInTheDocument()
    expect(screen.getByText('FOR_TIME')).toBeInTheDocument()
  })

  it('llama onEditar al hacer click en Editar', async () => {
    const onEditar = vi.fn()
    render(<WodCard wod={wod} onEditar={onEditar} />)
    await userEvent.click(screen.getByRole('button', { name: /editar/i }))
    expect(onEditar).toHaveBeenCalledWith(wod)
  })

  it('llama onEliminar al hacer click en Eliminar', async () => {
    const onEliminar = vi.fn()
    render(<WodCard wod={wod} onEliminar={onEliminar} />)
    await userEvent.click(screen.getByRole('button', { name: /eliminar/i }))
    expect(onEliminar).toHaveBeenCalledWith(wod.id)
  })

  it('no muestra botones si no se pasan callbacks', () => {
    render(<WodCard wod={wod} />)
    expect(screen.queryByRole('button', { name: /editar/i })).toBeNull()
    expect(screen.queryByRole('button', { name: /eliminar/i })).toBeNull()
  })
})
