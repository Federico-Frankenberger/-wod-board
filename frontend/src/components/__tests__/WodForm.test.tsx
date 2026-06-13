import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, it, expect, vi } from 'vitest'
import WodForm from '../WodForm'
import type { WodRequest } from '../../types/wod'
import { TipoWod } from '../../types/wod'

const validData: WodRequest = {
  nombre: 'Murph',
  diaSemana: 'Martes',
  fecha: '2026-06-12',
  tipo: TipoWod.FOR_TIME,
}

describe('WodForm', () => {
  it('submit vacío no llama onSubmit y muestra error', async () => {
    const onSubmit = vi.fn()
    render(<WodForm onSubmit={onSubmit} onCancel={vi.fn()} />)
    await userEvent.click(screen.getByRole('button', { name: /guardar/i }))
    expect(onSubmit).not.toHaveBeenCalled()
    expect(screen.getByText(/requerido/i)).toBeInTheDocument()
  })

  it('submit con datos válidos llama onSubmit', async () => {
    const onSubmit = vi.fn()
    render(<WodForm onSubmit={onSubmit} onCancel={vi.fn()} />)
    await userEvent.type(screen.getByLabelText(/nombre/i), validData.nombre)
    await userEvent.type(screen.getByLabelText(/día de la semana/i), validData.diaSemana)
    await userEvent.type(screen.getByLabelText(/fecha/i), validData.fecha)
    await userEvent.click(screen.getByRole('button', { name: /guardar/i }))
    expect(onSubmit).toHaveBeenCalledWith(validData)
  })

  it('pobla campos con initialValues cuando se pasan', () => {
    render(<WodForm initialValues={validData} onSubmit={vi.fn()} onCancel={vi.fn()} />)
    expect(screen.getByDisplayValue('Murph')).toBeInTheDocument()
    expect(screen.getByDisplayValue('Martes')).toBeInTheDocument()
  })

  // ── Bloques ────────────────────────────────────────────────────────────────

  it('agregar bloque muestra sección con campos del bloque', async () => {
    render(<WodForm onSubmit={vi.fn()} onCancel={vi.fn()} />)
    await userEvent.click(screen.getByRole('button', { name: /agregar bloque/i }))
    expect(screen.getByText('Bloque 1')).toBeInTheDocument()
    expect(screen.getByLabelText('Nombre *')).toBeInTheDocument()
    expect(screen.getByLabelText('Descripción *')).toBeInTheDocument()
  })

  it('eliminar bloque lo quita de la lista', async () => {
    render(<WodForm onSubmit={vi.fn()} onCancel={vi.fn()} />)
    await userEvent.click(screen.getByRole('button', { name: /agregar bloque/i }))
    expect(screen.getByText('Bloque 1')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: /eliminar bloque 1/i }))
    expect(screen.queryByText('Bloque 1')).not.toBeInTheDocument()
  })

  it('no permite agregar más de 4 bloques', async () => {
    render(<WodForm onSubmit={vi.fn()} onCancel={vi.fn()} />)
    for (let i = 0; i < 4; i++) {
      await userEvent.click(screen.getByRole('button', { name: /agregar bloque/i }))
    }
    expect(screen.queryByRole('button', { name: /agregar bloque/i })).not.toBeInTheDocument()
    expect(screen.getByText('Bloque 4')).toBeInTheDocument()
  })

  it('bloque sin nombre o descripción muestra error de validación', async () => {
    const onSubmit = vi.fn()
    render(<WodForm onSubmit={onSubmit} onCancel={vi.fn()} />)
    await userEvent.type(screen.getByLabelText('Nombre'), 'Grace')
    await userEvent.type(screen.getByLabelText(/día de la semana/i), 'Lunes')
    await userEvent.type(screen.getByLabelText(/fecha/i), '2026-06-12')
    await userEvent.click(screen.getByRole('button', { name: /agregar bloque/i }))
    // deja nombre y descripción vacíos
    await userEvent.click(screen.getByRole('button', { name: /guardar/i }))
    expect(onSubmit).not.toHaveBeenCalled()
    expect(screen.getByText(/cada bloque debe tener/i)).toBeInTheDocument()
  })

  it('submit con bloque válido usa el nombre ingresado', async () => {
    const onSubmit = vi.fn()
    render(<WodForm onSubmit={onSubmit} onCancel={vi.fn()} />)
    await userEvent.type(screen.getByLabelText('Nombre'), 'Grace')
    await userEvent.type(screen.getByLabelText(/día de la semana/i), 'Lunes')
    await userEvent.type(screen.getByLabelText(/fecha/i), '2026-06-12')
    await userEvent.click(screen.getByRole('button', { name: /agregar bloque/i }))
    await userEvent.type(screen.getByLabelText('Nombre *'), 'Warm Up')
    await userEvent.type(screen.getByLabelText('Descripción *'), '21-15-9 Thrusters')
    await userEvent.click(screen.getByRole('button', { name: /guardar/i }))
    expect(onSubmit).toHaveBeenCalled()
    const [arg] = (onSubmit as ReturnType<typeof vi.fn>).mock.calls[0] as [WodRequest]
    expect(arg.bloques).toHaveLength(1)
    expect(arg.bloques![0].nombre).toBe('Warm Up')
    expect(arg.bloques![0].descripcion).toBe('21-15-9 Thrusters')
  })

  it('poblado con initialValues con bloques muestra los bloques', () => {
    const withBloques: WodRequest = {
      ...validData,
      bloques: [{ nombre: 'Bloque 1', descripcion: '5 min', tipo: undefined }],
    }
    render(<WodForm initialValues={withBloques} onSubmit={vi.fn()} onCancel={vi.fn()} />)
    expect(screen.getByText('Bloque 1')).toBeInTheDocument()
    expect(screen.getByDisplayValue('5 min')).toBeInTheDocument()
  })
})
