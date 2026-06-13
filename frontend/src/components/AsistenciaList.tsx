import { useState, useEffect } from 'react'
import { obtenerAsistencia } from '../api/pizarra'
import type { AsistenciaItem } from '../types/pizarra'
import { Escala } from '../types/pizarra'

interface AsistenciaListProps {
  wodId: number
}

export default function AsistenciaList({ wodId }: AsistenciaListProps) {
  const [items, setItems] = useState<AsistenciaItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    setError('')
    obtenerAsistencia(wodId)
      .then(setItems)
      .catch(() => setError('Error al cargar la asistencia'))
      .finally(() => setLoading(false))
  }, [wodId])

  if (loading) return <p className="text-sm text-gray-400 py-2">Cargando asistencia...</p>
  if (error) return <p className="text-sm text-red-400 py-2">{error}</p>
  if (items.length === 0) return <p className="text-sm text-gray-400 py-2">Ningún atleta completó este WOD aún.</p>

  return (
    <ul className="divide-y divide-gray-700 mt-2">
      {items.map((item) => (
        <li key={item.email} className="py-2 flex items-center justify-between">
          <div>
            <p className="font-medium text-sm text-gray-100">{item.nombre}</p>
            <p className="text-xs text-gray-400">{item.email}</p>
          </div>
          <div className="text-right">
            <span
              className={`text-xs font-medium px-2 py-0.5 rounded-full ${
                item.escala === Escala.RX
                  ? 'bg-green-900 text-green-300'
                  : item.escala === Escala.ROOKIE
                  ? 'bg-blue-900 text-blue-300'
                  : 'bg-yellow-900 text-yellow-300'
              }`}
            >
              {item.escala}
            </span>
            <p className="text-xs text-gray-400 mt-0.5">
              {new Date(item.completadoEn).toLocaleString('es-AR')}
            </p>
          </div>
        </li>
      ))}
    </ul>
  )
}
