import { useState } from 'react'
import { Escala, EstadoEjecucion, type CompletarRequest } from '../types/pizarra'

function formatTiempo(seg: number): string {
  const m = Math.floor(seg / 60)
  const s = seg % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

interface CompletarModalProps {
  onConfirmar: (req: CompletarRequest) => void
  onCancelar: () => void
  loading?: boolean
  duracionSegundos?: number
  modo?: 'completar' | 'abandonar'
}

export default function CompletarModal({
  onConfirmar,
  onCancelar,
  loading,
  duracionSegundos,
  modo = 'completar',
}: CompletarModalProps) {
  const [escala, setEscala] = useState<Escala>(Escala.RX)
  const [nota, setNota] = useState('')

  const esAbandonar = modo === 'abandonar'

  const handleConfirmar = () => {
    onConfirmar({
      escala,
      nota,
      duracionSegundos,
      estado: esAbandonar ? EstadoEjecucion.ABANDONADO : EstadoEjecucion.COMPLETADO,
    })
  }

  return (
    <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50">
      <div className="bg-gray-800 rounded-xl shadow-lg p-6 w-full max-w-sm">
        <h2 className={`font-semibold text-lg mb-1 ${esAbandonar ? 'text-orange-400' : 'text-gray-50'}`}>
          {esAbandonar ? 'Registrar abandono' : 'Marcar como completado'}
        </h2>

        {duracionSegundos != null && (
          <p className="text-sm text-gray-400 mb-4">
            Tiempo registrado:{' '}
            <span className="font-mono font-semibold text-gray-100">{formatTiempo(duracionSegundos)}</span>
          </p>
        )}

        <div className="space-y-4">
          <div>
            <label className="block text-sm font-medium mb-1 text-gray-200" htmlFor="escala">Escala</label>
            <select
              id="escala"
              value={escala}
              onChange={(e) => setEscala(e.target.value as Escala)}
              className="w-full bg-gray-700 border border-gray-600 text-gray-50 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-red-500"
            >
              <option value={Escala.RX}>RX (como prescrito)</option>
              <option value={Escala.SCALED}>SCALED (con modificaciones)</option>
              <option value={Escala.ROOKIE}>ROOKIE (primera vez / nivel inicial)</option>
            </select>
          </div>
          <div>
            <div className="flex justify-between mb-1">
              <label className="text-sm font-medium text-gray-200" htmlFor="nota">Nota (opcional)</label>
              <span className="text-xs text-gray-400">{nota.length}/500</span>
            </div>
            <textarea
              id="nota"
              value={nota}
              onChange={(e) => setNota(e.target.value)}
              maxLength={500}
              rows={3}
              placeholder={esAbandonar ? '¿Qué pasó?' : '¿Cómo te fue? Tiempo, pesos, sensaciones...'}
              className="w-full bg-gray-700 border border-gray-600 text-gray-50 placeholder-gray-500 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-red-500"
            />
          </div>
        </div>

        <div className="flex gap-2 justify-end mt-4">
          <button
            type="button"
            onClick={onCancelar}
            className="px-4 py-2 text-sm rounded-lg border border-gray-600 text-gray-300 hover:bg-gray-700"
          >
            Cancelar
          </button>
          <button
            type="button"
            onClick={handleConfirmar}
            disabled={loading}
            className={`px-4 py-2 text-sm rounded-lg text-white disabled:opacity-50 ${
              esAbandonar ? 'bg-orange-500 hover:bg-orange-600' : 'bg-green-500 hover:bg-green-600'
            }`}
          >
            {loading ? 'Guardando...' : esAbandonar ? 'Registrar' : 'Confirmar'}
          </button>
        </div>
      </div>
    </div>
  )
}
