import { useState, useEffect } from 'react'
import { obtenerRacha } from '../api/pizarra'
import type { RachaData } from '../types/pizarra'

function streakEmoji(n: number): string {
  if (n === 0) return '💤'
  if (n < 3) return '🔥'
  if (n < 7) return '🔥🔥'
  if (n < 14) return '🔥🔥🔥'
  return '⚡🔥⚡'
}

function streakLabel(n: number): string {
  if (n === 0) return 'Sin racha activa'
  if (n === 1) return '¡Empezaste!'
  if (n < 4) return 'Calentando motores'
  if (n < 7) return '¡En movimiento!'
  if (n < 14) return '¡En racha!'
  if (n < 21) return '¡Imparable!'
  if (n < 30) return '¡Máquina!'
  return '🏆 LEYENDA'
}

function streakColorClass(n: number): string {
  if (n === 0) return 'text-gray-500'
  if (n < 4) return 'text-blue-400'
  if (n < 7) return 'text-amber-400'
  if (n < 14) return 'text-orange-400'
  return 'text-red-500'
}

export default function RachaWidget({ refreshTrigger = 0 }: { refreshTrigger?: number }) {
  const [racha, setRacha] = useState<RachaData | null>(null)

  useEffect(() => {
    obtenerRacha().then(setRacha).catch(() => undefined)
  }, [refreshTrigger])

  if (!racha) return null

  const pct = racha.rachaMaxima > 0
    ? Math.min(100, Math.round((racha.rachaActual / racha.rachaMaxima) * 100))
    : 0
  const esRecord = racha.rachaActual > 0 && racha.rachaActual >= racha.rachaMaxima

  return (
    <div className="bg-gray-800 rounded-xl shadow-lg p-5 border border-gray-700">
      {/* Header */}
      <p className="text-xs font-semibold uppercase tracking-widest text-gray-500 mb-4">Mis rachas</p>

      <div className="flex items-center gap-6">
        {/* Racha actual — protagonista */}
        <div className="flex-1 min-w-0">
          <div className="flex items-end gap-2 mb-1">
            <span className={`text-5xl font-black tabular-nums leading-none ${streakColorClass(racha.rachaActual)}`}>
              {racha.rachaActual}
            </span>
            <span className="text-gray-400 text-sm mb-1">días</span>
            <span className="text-2xl mb-0.5">{streakEmoji(racha.rachaActual)}</span>
          </div>
          <p className={`text-sm font-semibold ${streakColorClass(racha.rachaActual)}`}>
            {streakLabel(racha.rachaActual)}
          </p>
          {racha.fechaInicioRachaActual && racha.rachaActual > 0 && (
            <p className="text-xs text-gray-500 mt-0.5">Desde {racha.fechaInicioRachaActual}</p>
          )}
        </div>

        {/* Separador */}
        <div className="w-px h-14 bg-gray-700 shrink-0" />

        {/* Récord */}
        <div className="text-center shrink-0">
          <div className="flex items-center gap-1 justify-center mb-0.5">
            <span className="text-lg">🏆</span>
            <span className="text-2xl font-black text-gray-200 tabular-nums">{racha.rachaMaxima}</span>
          </div>
          <p className="text-xs text-gray-500">mejor racha</p>
          {esRecord && (
            <span className="text-xs font-bold text-amber-400 mt-1 block">¡Récord!</span>
          )}
        </div>
      </div>

      {/* Barra de progreso vs récord */}
      {racha.rachaMaxima > 0 && (
        <div className="mt-4">
          <div className="flex justify-between text-xs text-gray-500 mb-1">
            <span>Progreso hacia el récord</span>
            <span>{pct}%</span>
          </div>
          <div className="h-2 bg-gray-700 rounded-full overflow-hidden">
            <div
              className={`h-full rounded-full transition-all duration-500 ${
                pct >= 100 ? 'bg-amber-400' : pct >= 70 ? 'bg-orange-500' : pct >= 40 ? 'bg-amber-500' : 'bg-blue-500'
              }`}
              style={{ width: `${pct}%` }}
            />
          </div>
        </div>
      )}
    </div>
  )
}
