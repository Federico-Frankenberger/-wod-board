import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, it, expect, vi } from 'vitest'
import CompletarModal from '../CompletarModal'
import { Escala, EstadoEjecucion } from '../../types/pizarra'

describe('CompletarModal', () => {
  it('botón confirmar habilitado con escala RX por defecto', () => {
    render(<CompletarModal onConfirmar={vi.fn()} onCancelar={vi.fn()} />)
    expect(screen.getByRole('button', { name: /confirmar/i })).toBeEnabled()
  })

  it('escala RX seleccionada por defecto', () => {
    render(<CompletarModal onConfirmar={vi.fn()} onCancelar={vi.fn()} />)
    expect(screen.getByLabelText(/escala/i)).toHaveValue(Escala.RX)
  })

  it('llama onConfirmar con escala RX y estado COMPLETADO por defecto', async () => {
    const onConfirmar = vi.fn()
    render(<CompletarModal onConfirmar={onConfirmar} onCancelar={vi.fn()} />)
    await userEvent.click(screen.getByRole('button', { name: /confirmar/i }))
    expect(onConfirmar).toHaveBeenCalledWith({
      escala: Escala.RX,
      nota: '',
      duracionSegundos: undefined,
      estado: EstadoEjecucion.COMPLETADO,
    })
  })

  it('incluye nota y escala en el callback cuando se escribe', async () => {
    const onConfirmar = vi.fn()
    render(<CompletarModal onConfirmar={onConfirmar} onCancelar={vi.fn()} />)
    await userEvent.selectOptions(screen.getByLabelText(/escala/i), Escala.SCALED)
    await userEvent.type(screen.getByLabelText(/nota/i), 'Fue difícil')
    await userEvent.click(screen.getByRole('button', { name: /confirmar/i }))
    expect(onConfirmar).toHaveBeenCalledWith({
      escala: Escala.SCALED,
      nota: 'Fue difícil',
      duracionSegundos: undefined,
      estado: EstadoEjecucion.COMPLETADO,
    })
  })

  it('muestra contador de caracteres de la nota', async () => {
    render(<CompletarModal onConfirmar={vi.fn()} onCancelar={vi.fn()} />)
    expect(screen.getByText('0/500')).toBeInTheDocument()
    await userEvent.type(screen.getByLabelText(/nota/i), 'Hola')
    expect(screen.getByText('4/500')).toBeInTheDocument()
  })

  it('muestra el tiempo registrado cuando se proporciona duracion', () => {
    render(<CompletarModal onConfirmar={vi.fn()} onCancelar={vi.fn()} duracionSegundos={125} />)
    expect(screen.getByText('02:05')).toBeInTheDocument()
  })

  it('modo abandonar cambia titulo y color del boton', () => {
    render(<CompletarModal onConfirmar={vi.fn()} onCancelar={vi.fn()} modo="abandonar" />)
    expect(screen.getByText('Registrar abandono')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /registrar/i })).toBeInTheDocument()
  })

  it('modo abandonar envía estado ABANDONADO', async () => {
    const onConfirmar = vi.fn()
    render(<CompletarModal onConfirmar={onConfirmar} onCancelar={vi.fn()} modo="abandonar" />)
    await userEvent.click(screen.getByRole('button', { name: /registrar/i }))
    expect(onConfirmar).toHaveBeenCalledWith(
      expect.objectContaining({ estado: EstadoEjecucion.ABANDONADO })
    )
  })
})
