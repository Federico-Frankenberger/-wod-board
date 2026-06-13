import { useState, type FormEvent } from 'react'
import { TipoWod, type BloqueWodRequest, type WodRequest } from '../types/wod'

interface WodFormProps {
  initialValues?: WodRequest
  onSubmit: (req: WodRequest) => void
  onCancel: () => void
  loading?: boolean
}

const EMPTY_BLOQUE: BloqueWodRequest = { nombre: '', tipo: '', descripcion: '', observaciones: '', duracion: '' }

const inputClass = 'w-full bg-gray-700 border border-gray-600 text-gray-50 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-red-500'
const smallInputClass = 'w-full bg-gray-700 border border-gray-600 text-gray-50 rounded px-2 py-1.5 text-sm focus:outline-none focus:ring-1 focus:ring-red-500'

function derivarTipo(bloques: BloqueWodRequest[]): WodRequest['tipo'] {
  const conTipo = bloques.find(b => !!b.tipo)
  return (conTipo?.tipo as WodRequest['tipo']) ?? TipoWod.FOR_TIME
}

export default function WodForm({ initialValues, onSubmit, onCancel, loading }: WodFormProps) {
  const [nombre, setNombre] = useState(initialValues?.nombre ?? '')
  const [diaSemana, setDiaSemana] = useState(initialValues?.diaSemana ?? '')
  const [fecha, setFecha] = useState(initialValues?.fecha ?? '')
  const [bloques, setBloques] = useState<BloqueWodRequest[]>(initialValues?.bloques ?? [])
  const [error, setError] = useState('')

  const handleAgregarBloque = () => {
    if (bloques.length >= 4) return
    setBloques([...bloques, { ...EMPTY_BLOQUE }])
  }

  const handleEliminarBloque = (i: number) => {
    setBloques(bloques.filter((_, idx) => idx !== i))
  }

  const handleBloqueChange = (i: number, field: keyof BloqueWodRequest, value: string) => {
    setBloques(bloques.map((b, idx) => idx === i ? { ...b, [field]: value } : b))
  }

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    if (!nombre || !diaSemana || !fecha) {
      setError('Nombre, día y fecha son requeridos')
      return
    }
    for (const b of bloques) {
      if (!b.nombre || !b.descripcion) {
        setError('Cada bloque debe tener nombre y descripción')
        return
      }
    }
    setError('')
    const bloquesPayload: BloqueWodRequest[] = bloques.map((b) => ({
      nombre: b.nombre,
      tipo: b.tipo || undefined,
      descripcion: b.descripcion,
      observaciones: b.observaciones || undefined,
      duracion: b.duracion || undefined,
    }))
    onSubmit({
      nombre,
      diaSemana,
      fecha,
      tipo: derivarTipo(bloques),
      bloques: bloquesPayload.length > 0 ? bloquesPayload : undefined,
    })
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-3" noValidate>
      <div>
        <label className="block text-sm font-medium mb-1 text-gray-200" htmlFor="nombre">Nombre</label>
        <input
          id="nombre"
          type="text"
          value={nombre}
          onChange={(e) => setNombre(e.target.value)}
          className={inputClass}
        />
      </div>
      <div>
        <label className="block text-sm font-medium mb-1 text-gray-200" htmlFor="diaSemana">Día de la semana</label>
        <input
          id="diaSemana"
          type="text"
          value={diaSemana}
          onChange={(e) => setDiaSemana(e.target.value)}
          className={inputClass}
          placeholder="Lunes"
        />
      </div>
      <div>
        <label className="block text-sm font-medium mb-1 text-gray-200" htmlFor="fecha">Fecha</label>
        <input
          id="fecha"
          type="date"
          value={fecha}
          onChange={(e) => setFecha(e.target.value)}
          className={inputClass}
        />
      </div>

      {/* Bloques de entrenamiento */}
      <div className="border-t border-gray-700 pt-3 mt-3">
        <div className="flex items-center justify-between mb-3">
          <span className="text-sm font-medium text-gray-200">Bloques ({bloques.length}/4)</span>
          {bloques.length < 4 && (
            <button
              type="button"
              onClick={handleAgregarBloque}
              className="flex items-center gap-1.5 bg-red-500 hover:bg-red-600 text-white text-sm font-semibold px-3 py-1.5 rounded-lg transition-colors"
            >
              <span className="text-base leading-none">+</span>
              Agregar bloque
            </button>
          )}
        </div>

        {bloques.length === 0 && (
          <p className="text-xs text-gray-500 italic mb-2">
            Los bloques permiten estructurar el WOD en partes (warm-up, fuerza, WOD, etc.).
          </p>
        )}

        {bloques.map((bloque, i) => (
          <div key={i} className="bg-gray-700 rounded-lg p-3 mb-2 space-y-2">
            <div className="flex items-center justify-between mb-1">
              <span className="text-xs font-semibold text-gray-300 uppercase">Bloque {i + 1}</span>
              <button
                type="button"
                onClick={() => handleEliminarBloque(i)}
                className="text-gray-400 hover:text-red-400 text-sm leading-none"
                aria-label={`Eliminar bloque ${i + 1}`}
              >
                ×
              </button>
            </div>
            <div className="mb-2">
              <label className="block text-xs text-gray-300 mb-0.5" htmlFor={`bloque-nombre-${i}`}>
                Nombre *
              </label>
              <input
                id={`bloque-nombre-${i}`}
                type="text"
                value={bloque.nombre}
                onChange={(e) => handleBloqueChange(i, 'nombre', e.target.value)}
                placeholder="Ej: Warm Up, Fuerza, WOD"
                className={smallInputClass}
              />
            </div>
            <div className="grid grid-cols-2 gap-2">
              <div>
                <label className="block text-xs text-gray-300 mb-0.5" htmlFor={`bloque-tipo-${i}`}>
                  Tipo
                </label>
                <select
                  id={`bloque-tipo-${i}`}
                  value={bloque.tipo ?? ''}
                  onChange={(e) => handleBloqueChange(i, 'tipo', e.target.value)}
                  className={smallInputClass}
                >
                  <option value="">—</option>
                  {Object.values(TipoWod).map((t) => (
                    <option key={t} value={t}>{t}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-xs text-gray-300 mb-0.5" htmlFor={`bloque-duracion-${i}`}>
                  Duración
                </label>
                <input
                  id={`bloque-duracion-${i}`}
                  type="text"
                  value={bloque.duracion ?? ''}
                  onChange={(e) => handleBloqueChange(i, 'duracion', e.target.value)}
                  placeholder="15 min"
                  className={smallInputClass}
                />
              </div>
              <div className="col-span-2">
                <label className="block text-xs text-gray-300 mb-0.5" htmlFor={`bloque-descripcion-${i}`}>
                  Descripción *
                </label>
                <textarea
                  id={`bloque-descripcion-${i}`}
                  value={bloque.descripcion}
                  onChange={(e) => handleBloqueChange(i, 'descripcion', e.target.value)}
                  rows={2}
                  className={smallInputClass}
                />
              </div>
              <div className="col-span-2">
                <label className="block text-xs text-gray-300 mb-0.5" htmlFor={`bloque-obs-${i}`}>
                  Observaciones
                </label>
                <input
                  id={`bloque-obs-${i}`}
                  type="text"
                  value={bloque.observaciones ?? ''}
                  onChange={(e) => handleBloqueChange(i, 'observaciones', e.target.value)}
                  className={smallInputClass}
                />
              </div>
            </div>
          </div>
        ))}
      </div>

      {error && <p className="text-red-400 text-sm">{error}</p>}
      <div className="flex gap-2 justify-end pt-2">
        <button
          type="button"
          onClick={onCancel}
          className="px-4 py-2 text-sm rounded-lg border border-gray-600 text-gray-300 hover:bg-gray-700"
        >
          Cancelar
        </button>
        <button
          type="submit"
          disabled={loading}
          className="px-4 py-2 text-sm rounded-lg bg-red-500 text-white hover:bg-red-600 disabled:opacity-50"
        >
          {loading ? 'Guardando...' : 'Guardar'}
        </button>
      </div>
    </form>
  )
}
