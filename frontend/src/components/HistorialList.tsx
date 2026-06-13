import { useState } from 'react'
import { obtenerWod } from '../api/wods'
import type { HistorialItem } from '../types/historial'
import type { Wod } from '../types/wod'
import { Escala, EstadoEjecucion } from '../types/pizarra'

interface HistorialListProps {
  items: HistorialItem[]
}

const tipoColors: Record<string, string> = {
  AMRAP: 'bg-purple-900 text-purple-300',
  EMOM: 'bg-blue-900 text-blue-300',
  FOR_TIME: 'bg-green-900 text-green-300',
  CHIPPER: 'bg-orange-900 text-orange-300',
  TABATA: 'bg-red-900 text-red-300',
  OTRO: 'bg-gray-700 text-gray-300',
}

function formatTiempo(seg: number): string {
  const m = Math.floor(seg / 60)
  const s = seg % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

export default function HistorialList({ items }: HistorialListProps) {
  const [expandedKey, setExpandedKey] = useState<string | null>(null)
  const [detalles, setDetalles] = useState<Record<number, Wod>>({})
  const [loadingId, setLoadingId] = useState<number | null>(null)

  const handleToggle = async (item: HistorialItem) => {
    const key = `${item.wodId}-${item.completadoEn}`
    if (expandedKey === key) {
      setExpandedKey(null)
      return
    }
    setExpandedKey(key)
    if (detalles[item.wodId]) return
    setLoadingId(item.wodId)
    try {
      const wod = await obtenerWod(item.wodId)
      setDetalles(prev => ({ ...prev, [item.wodId]: wod }))
    } catch {
      // silencioso
    } finally {
      setLoadingId(null)
    }
  }

  return (
    <div className="space-y-2">
      {items.map((item) => {
        const key = `${item.wodId}-${item.completadoEn}`
        const isExpanded = expandedKey === key
        const detalle = detalles[item.wodId]
        const isLoading = loadingId === item.wodId && isExpanded

        const escalaBadgeClass =
          item.escala === Escala.RX
            ? 'bg-green-900 text-green-300'
            : item.escala === Escala.ROOKIE
            ? 'bg-blue-900 text-blue-300'
            : 'bg-yellow-900 text-yellow-300'

        const abandonado = item.estado === EstadoEjecucion.ABANDONADO

        return (
          <div
            key={key}
            className="bg-gray-800 rounded-xl shadow overflow-hidden"
          >
            {/* Fila resumen — clickeable */}
            <div
              className="flex items-center justify-between p-4 cursor-pointer hover:bg-white/5 transition-colors"
              onClick={() => void handleToggle(item)}
            >
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 flex-wrap mb-0.5">
                  <span className="font-semibold text-gray-50 truncate">{item.nombreWod}</span>
                  <span className={`text-xs font-medium px-2 py-0.5 rounded-full shrink-0 ${escalaBadgeClass}`}>
                    {item.escala}
                  </span>
                  {abandonado && (
                    <span className="text-xs font-medium px-2 py-0.5 rounded-full bg-orange-900 text-orange-300 shrink-0">
                      Abandonado
                    </span>
                  )}
                </div>
                <div className="flex items-center gap-3 text-xs text-gray-400 flex-wrap">
                  <span>{item.fechaWod}</span>
                  <span className={`px-1.5 py-0.5 rounded ${tipoColors[item.tipoWod] ?? 'bg-gray-700 text-gray-300'}`}>
                    {item.tipoWod}
                  </span>
                  {item.duracionSegundos != null && item.duracionSegundos > 0 && (
                    <span className="font-mono text-gray-300">{formatTiempo(item.duracionSegundos)}</span>
                  )}
                </div>
              </div>
              <span className={`text-gray-400 ml-3 transition-transform duration-200 ${isExpanded ? 'rotate-180' : ''}`}>
                ▾
              </span>
            </div>

            {/* Panel expandido */}
            {isExpanded && (
              <div className="border-t border-gray-700 px-4 pb-4 pt-3">
                {/* Resultado del atleta */}
                <div className="mb-3 p-3 bg-gray-700/50 rounded-lg">
                  <p className="text-xs font-semibold text-gray-400 uppercase tracking-wide mb-1.5">Mi resultado</p>
                  <div className="flex flex-wrap gap-x-4 gap-y-1 text-sm">
                    <span>
                      <span className="text-gray-400">Escala: </span>
                      <span className={`font-medium px-1.5 py-0.5 rounded text-xs ${escalaBadgeClass}`}>{item.escala}</span>
                    </span>
                    {item.duracionSegundos != null && item.duracionSegundos > 0 && (
                      <span>
                        <span className="text-gray-400">Tiempo: </span>
                        <span className="font-mono text-gray-100">{formatTiempo(item.duracionSegundos)}</span>
                      </span>
                    )}
                    <span>
                      <span className="text-gray-400">Estado: </span>
                      <span className={abandonado ? 'text-orange-400' : 'text-green-400'}>
                        {abandonado ? 'Abandonado' : 'Completado'}
                      </span>
                    </span>
                  </div>
                  {item.nota && (
                    <p className="text-sm text-gray-300 mt-1.5 italic">"{item.nota}"</p>
                  )}
                </div>

                {/* Detalle del WOD */}
                {isLoading && (
                  <p className="text-gray-400 text-sm">Cargando detalle del WOD...</p>
                )}
                {!isLoading && detalle && (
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
                    {!detalle.descripcion && detalle.bloques.length === 0 && (
                      <p className="text-gray-500 text-sm italic">Sin descripción disponible.</p>
                    )}
                  </>
                )}
              </div>
            )}
          </div>
        )
      })}
    </div>
  )
}
