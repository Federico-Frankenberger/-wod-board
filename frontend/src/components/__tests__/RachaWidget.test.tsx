import { render, screen } from '@testing-library/react'
import { describe, it, expect, vi } from 'vitest'
import RachaWidget from '../RachaWidget'
import type { RachaData } from '../../types/pizarra'

vi.mock('../../api/pizarra', () => ({
  obtenerRacha: vi.fn().mockResolvedValue({ rachaActual: 3, rachaMaxima: 6 } satisfies RachaData),
}))

describe('RachaWidget', () => {
  it('renderiza rachaActual y rachaMaxima', async () => {
    render(<RachaWidget />)
    expect(await screen.findByText('3')).toBeInTheDocument()
    expect(screen.getByText('6')).toBeInTheDocument()
  })
})
