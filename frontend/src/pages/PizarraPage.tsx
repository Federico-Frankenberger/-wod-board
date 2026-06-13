import { useState, useEffect } from 'react'
import { obtenerWodHoy, completarWod, resetearWod } from '../api/pizarra'
import CompletarModal from '../components/CompletarModal'
import RachaWidget from '../components/RachaWidget'
import type { WodHoy, CompletarRequest } from '../types/pizarra'
import { EstadoEjecucion } from '../types/pizarra'

type ModalModo = 'completar' | 'abandonar'

function formatTiempo(seg: number): string {
  const m = Math.floor(seg / 60)
  const s = seg % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function timerKey(wodId: number) {
  return `wod-board-timer-${wodId}`
}

export default function PizarraPage() {
  const [wod, setWod] = useState<WodHoy | null | undefined>(undefined)
  const [loading, setLoading] = useState(true)
  const [timerRunning, setTimerRunning] = useState(false)
  const [startTime, setStartTime] = useState<number | null>(null)
  const [elapsed, setElapsed] = useState(0)
  const [frozen, setFrozen] = useState(false)
  const [modalModo, setModalModo] = useState<ModalModo | null>(null)
  const [completando, setCompletando] = useState(false)
  const [error, setError] = useState('')
  const [detailExpanded, setDetailExpanded] = useState(false)
  const [rachaKey, setRachaKey] = useState(0)

  const cargarWod = async () => {
    setLoading(true)
    setError('')
    try {
      const data = await obtenerWodHoy()
      setWod(data)
      if (data) {
        if (data.completadoPorMi) {
          setTimerRunning(false)
          setElapsed(data.duracionMiEjecucion ?? 0)
          localStorage.removeItem(timerKey(data.id))
        } else {
          const saved = localStorage.getItem(timerKey(data.id))
          if (saved) {
            const t = Number(saved)
            setStartTime(t)
            setElapsed(Math.floor((Date.now() - t) / 1000))
            setTimerRunning(true)
          } else {
            setTimerRunning(false)
            setElapsed(0)
          }
        }
      }
    } catch {
      setError('Error al cargar el WOD del día')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { void cargarWod() }, [])

  useEffect(() => {
    if (!timerRunning || !startTime) return
    const interval = setInterval(() => {
      setElapsed(Math.floor((Date.now() - startTime) / 1000))
    }, 1000)
    return () => clearInterval(interval)
  }, [timerRunning, startTime])

  const handleIniciar = () => {
    const now = Date.now()
    localStorage.setItem(timerKey(wod!.id), String(now))
    setStartTime(now)
    setElapsed(0)
    setFrozen(false)
    setTimerRunning(true)
  }

  const handleAbrirModal = (modo: ModalModo) => {
    const snapshot = startTime ? Math.floor((Date.now() - startTime) / 1000) : elapsed
    setElapsed(snapshot)
    setTimerRunning(false)
    setFrozen(true)
    setModalModo(modo)
  }

  const handleModalConfirmar = async (req: CompletarRequest) => {
    if (!wod) return
    setCompletando(true)
    try {
      await completarWod(wod.id, req)
      localStorage.removeItem(timerKey(wod.id))
      setModalModo(null)
      setFrozen(false)
      setRachaKey(k => k + 1)
      await cargarWod()
    } catch {
      setError('Error al registrar el WOD')
      setModalModo(null)
    } finally {
      setCompletando(false)
    }
  }

  const handleResetear = async () => {
    if (!wod) return
    setError('')
    try {
      await resetearWod(wod.id)
      localStorage.removeItem(timerKey(wod.id))
      setTimerRunning(false)
      setFrozen(false)
      setElapsed(0)
      setStartTime(null)
      setRachaKey(k => k + 1)
      await cargarWod()
    } catch {
      setError('Error al resetear el WOD')
    }
  }

  const ya = wod?.completadoPorMi ?? false
  const estadoFinal = wod?.estadoMiEjecucion

  return (
    <div className="relative min-h-screen bg-cover bg-center bg-fixed" style={{ backgroundImage: "url('/bg-opcional-1.png')" }}>
      <div className="absolute inset-0 bg-gray-900/80" />
      <div className="relative max-w-2xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-6 text-gray-50">Pizarra del día</h1>

      <div className="mb-6">
        <RachaWidget refreshTrigger={rachaKey} />
      </div>

      {loading && <p className="text-gray-400">Cargando...</p>}
      {error && <p className="text-red-400">{error}</p>}

      {!loading && wod === null && (
        <div className="bg-gray-800 rounded-xl shadow p-8 text-center text-gray-400">
          <p className="font-medium">No hay WOD programado para hoy.</p>
          <p className="text-sm mt-1">Volvé mañana.</p>
        </div>
      )}

      {!loading && wod && (
        <div className="bg-gray-800 rounded-xl shadow p-6">
          <div className="flex items-start justify-between mb-3 gap-3">
            <h2 className="text-xl font-bold text-gray-50">{wod.nombre}</h2>
            <div className="flex flex-wrap gap-1 justify-end shrink-0">
              {(wod.bloques && wod.bloques.length > 0
                ? [...new Set(wod.bloques.map(b => b.tipo).filter(Boolean))]
                : [wod.tipo]
              ).map((t, idx) => (
                <span key={idx} className="text-xs bg-blue-900 text-blue-300 px-2 py-0.5 rounded-full">{t}</span>
              ))}
            </div>
          </div>
          <div className="flex items-center justify-between mb-3">
            <p className="text-sm text-gray-400">{wod.diaSemana} · {wod.fecha}</p>
            {(wod.descripcion || (wod.bloques && wod.bloques.length > 0)) && (
              <button
                onClick={() => setDetailExpanded(v => !v)}
                className={`flex items-center gap-1.5 text-xs font-semibold px-3 py-1.5 rounded-lg border transition-all duration-150 ${
                  detailExpanded
                    ? 'bg-gray-700 border-gray-600 text-gray-300 hover:bg-gray-600'
                    : 'bg-red-500/20 border-red-500/50 text-red-400 hover:bg-red-500/30 hover:border-red-400'
                }`}
              >
                <span className={`transition-transform duration-200 text-sm leading-none ${detailExpanded ? 'rotate-180' : ''}`}>▾</span>
                <span>{detailExpanded ? 'Ocultar detalle' : 'Ver detalle'}</span>
              </button>
            )}
          </div>

          {detailExpanded && (
            <>
              {wod.descripcion && (
                <p className="text-gray-200 mb-4 whitespace-pre-wrap">{wod.descripcion}</p>
              )}

              {wod.bloques && wod.bloques.length > 0 && (
                <div className="space-y-3 mb-6">
                  {wod.bloques.map((bloque) => (
                    <div key={bloque.id} className="bg-gray-700 rounded-lg p-4 border-l-4 border-red-500">
                      <div className="flex items-center gap-2 mb-1">
                        <span className="font-semibold text-gray-100">{bloque.nombre}</span>
                        {bloque.tipo && (
                          <span className="text-xs bg-blue-900 text-blue-300 px-2 py-0.5 rounded-full">{bloque.tipo}</span>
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
          )}

          {!detailExpanded && <div className="mb-4" />}

          {/* Timer display */}
          {(timerRunning || frozen || (ya && elapsed > 0)) && (
            <div className="flex items-center justify-center mb-6">
              <div className={`text-5xl font-mono font-bold tabular-nums ${
                timerRunning
                  ? 'text-red-500'
                  : frozen
                  ? 'text-gray-100'
                  : ya && estadoFinal === EstadoEjecucion.COMPLETADO
                  ? 'text-green-400'
                  : 'text-orange-400'
              }`}>
                {formatTiempo(elapsed)}
              </div>
              {frozen && (
                <span className="ml-3 text-xs text-gray-400 font-medium uppercase tracking-wide">congelado</span>
              )}
            </div>
          )}

          {/* Estado completado/abandonado */}
          {ya && (
            <div className={`flex items-center gap-2 font-medium mb-4 ${
              estadoFinal === EstadoEjecucion.ABANDONADO ? 'text-orange-400' : 'text-green-400'
            }`}>
              <span>{estadoFinal === EstadoEjecucion.ABANDONADO ? 'Abandonado' : 'Completado'}</span>
              {elapsed > 0 && (
                <span className="text-sm font-mono font-normal text-gray-400">({formatTiempo(elapsed)})</span>
              )}
            </div>
          )}

          {/* Botones */}
          <div className="flex flex-wrap gap-3">
            {!ya && !timerRunning && !frozen && (
              <button
                onClick={handleIniciar}
                className="bg-red-500 text-white px-6 py-2 rounded-lg hover:bg-red-600 font-medium"
              >
                Iniciar WOD
              </button>
            )}

            {!ya && timerRunning && (
              <>
                <button
                  onClick={() => handleAbrirModal('completar')}
                  className="bg-green-500 text-white px-6 py-2 rounded-lg hover:bg-green-600 font-medium"
                >
                  Completar WOD
                </button>
                <button
                  onClick={() => handleAbrirModal('abandonar')}
                  className="bg-orange-500 text-white px-5 py-2 rounded-lg hover:bg-orange-600 font-medium"
                >
                  Abandonar
                </button>
                <button
                  onClick={handleResetear}
                  className="text-gray-400 border border-gray-600 px-4 py-2 rounded-lg hover:bg-gray-700 text-sm"
                >
                  Resetear
                </button>
              </>
            )}

            {!ya && frozen && (
              <>
                <button
                  onClick={() => setModalModo('completar')}
                  className="bg-green-500 text-white px-6 py-2 rounded-lg hover:bg-green-600 font-medium"
                >
                  Registrar resultado
                </button>
                <button
                  onClick={handleResetear}
                  className="text-gray-400 border border-gray-600 px-4 py-2 rounded-lg hover:bg-gray-700 text-sm"
                >
                  Resetear
                </button>
              </>
            )}

            {ya && (
              <button
                onClick={handleResetear}
                className="text-gray-400 border border-gray-600 px-4 py-2 rounded-lg hover:bg-gray-700 text-sm"
              >
                Resetear y volver a intentar
              </button>
            )}
          </div>
        </div>
      )}

      {modalModo && (
        <CompletarModal
          modo={modalModo}
          duracionSegundos={elapsed}
          onConfirmar={handleModalConfirmar}
          onCancelar={() => setModalModo(null)}
          loading={completando}
        />
      )}
    </div>
  </div>
  )
}
