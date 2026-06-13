import { useState, useEffect } from 'react'
import { obtenerSemana } from '../api/pizarra'
import { obtenerWod } from '../api/wods'
import type { SemanaItem } from '../types/pizarra'
import type { Wod } from '../types/wod'

const tipoColors: Record<string, string> = {
  AMRAP: 'bg-purple-900 text-purple-300',
  EMOM: 'bg-blue-900 text-blue-300',
  FOR_TIME: 'bg-green-900 text-green-300',
  CHIPPER: 'bg-orange-900 text-orange-300',
  TABATA: 'bg-red-900 text-red-300',
  OTRO: 'bg-gray-700 text-gray-300',
}

export default function SemanaPage() {
  const [semana, setSemana] = useState<SemanaItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [expandedId, setExpandedId] = useState<number | null>(null)
  const [detalles, setDetalles] = useState<Record<number, Wod>>({})
  const [loadingId, setLoadingId] = useState<number | null>(null)

  useEffect(() => {
    setLoading(true)
    setError('')
    obtenerSemana()
      .then(setSemana)
      .catch(() => setError('Error al cargar la programación semanal'))
      .finally(() => setLoading(false))
  }, [])

  const handleToggle = async (id: number) => {
    if (expandedId === id) {
      setExpandedId(null)
      return
    }
    setExpandedId(id)
    if (detalles[id]) return
    setLoadingId(id)
    try {
      const wod = await obtenerWod(id)
      setDetalles(prev => ({ ...prev, [id]: wod }))
    } catch {
      // silencioso
    } finally {
      setLoadingId(null)
    }
  }

  const hoy = new Date().toISOString().split('T')[0]

  return (
    <div className="relative min-h-screen bg-cover bg-center bg-fixed" style={{ backgroundImage: "url('/bg-opcional-3.png')" }}>
      <div className="absolute inset-0 bg-gray-900/80" />
      <div className="relative max-w-2xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-6 text-gray-50">Programación Semanal</h1>

      {loading && <p className="text-gray-400">Cargando...</p>}
      {error && <p className="text-red-400">{error}</p>}

      <div className="space-y-3">
        {semana.map((item) => {
          const esHoy = item.fecha === hoy
          const isExpanded = item.wod != null && expandedId === item.wod.id
          const detalle = item.wod ? detalles[item.wod.id] : null
          const isLoadingThis = item.wod != null && loadingId === item.wod.id

          return (
            <div
              key={item.fecha}
              className={`rounded-xl shadow border-2 overflow-hidden ${
                esHoy ? 'border-red-500 bg-red-900/20' : 'border-transparent bg-gray-800'
              }`}
            >
              <div
                className={`p-4 ${item.wod ? 'cursor-pointer hover:bg-white/5 transition-colors' : ''}`}
                onClick={() => item.wod && void handleToggle(item.wod.id)}
              >
                <div className="flex items-center justify-between mb-1">
                  <p className={`font-semibold ${esHoy ? 'text-red-400' : 'text-gray-200'}`}>
                    {item.diaSemana}
                    {esHoy && (
                      <span className="ml-2 text-xs font-medium bg-red-500 text-white px-2 py-0.5 rounded-full">
                        Hoy
                      </span>
                    )}
                  </p>
                  <p className="text-sm text-gray-400">{item.fecha}</p>
                </div>
                {item.wod ? (
                  <div className="flex items-center justify-between">
                    <div className="flex items-start gap-2 flex-wrap">
                      <p className="font-medium text-gray-100">{item.wod.nombre}</p>
                      <div className="flex flex-wrap gap-1">
                        {(item.wod.tiposBloques && item.wod.tiposBloques.length > 0
                          ? item.wod.tiposBloques
                          : [item.wod.tipo]
                        ).map((t, idx) => (
                          <span
                            key={idx}
                            className={`text-xs font-medium px-2 py-0.5 rounded-full ${
                              tipoColors[t] ?? 'bg-gray-700 text-gray-300'
                            }`}
                          >
                            {t}
                          </span>
                        ))}
                      </div>
                    </div>
                    <span className={`text-gray-400 text-sm transition-transform duration-200 ${isExpanded ? 'rotate-180' : ''}`}>
                      ▾
                    </span>
                  </div>
                ) : (
                  <p className="text-sm text-gray-400 italic">Sin WOD programado</p>
                )}
              </div>

              {isExpanded && (
                <div className="border-t border-gray-700 px-4 pb-4 pt-3">
                  {isLoadingThis ? (
                    <p className="text-gray-400 text-sm">Cargando detalle...</p>
                  ) : detalle ? (
                    <>
                      {detalle.descripcion && (
                        <p className="text-gray-300 text-sm whitespace-pre-wrap mb-3">{detalle.descripcion}</p>
                      )}
                      {detalle.bloques.length > 0 && (
                        <div className="space-y-2">
                          {detalle.bloques.map((bloque) => (
                            <div key={bloque.id} className="bg-gray-700 rounded-lg p-3 border-l-4 border-red-500">
                              <div className="flex items-center gap-2 mb-1">
                                <span className="text-sm font-semibold text-gray-100">{bloque.nombre}</span>
                                {bloque.tipo && (
                                  <span className={`text-xs px-1.5 py-0.5 rounded ${tipoColors[bloque.tipo] ?? 'bg-gray-600 text-gray-300'}`}>
                                    {bloque.tipo}
                                  </span>
                                )}
                                {bloque.duracion && (
                                  <span className="text-xs text-amber-400 font-medium ml-auto">{bloque.duracion}</span>
                                )}
                              </div>
                              <p className="text-gray-300 text-sm whitespace-pre-wrap">{bloque.descripcion}</p>
                              {bloque.observaciones && (
                                <p className="text-gray-400 text-xs mt-1 italic">{bloque.observaciones}</p>
                              )}
                            </div>
                          ))}
                        </div>
                      )}
                    </>
                  ) : null}
                </div>
              )}
            </div>
          )
        })}
      </div>
    </div>
  </div>
  )
}
