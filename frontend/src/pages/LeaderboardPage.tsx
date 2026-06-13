import { useState, useEffect } from 'react'
import { obtenerLeaderboard } from '../api/leaderboard'
import type { LeaderboardItem } from '../types/leaderboard'
import { Escala, EstadoEjecucion } from '../types/pizarra'

const MEDALS: Record<number, string> = { 1: '🥇', 2: '🥈', 3: '🥉' }

function formatTiempo(seg: number | null): string {
  if (seg == null) return '—'
  const m = Math.floor(seg / 60)
  const s = seg % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

const inputClass = 'bg-gray-700 border border-gray-600 text-gray-50 rounded-lg px-3 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-red-500'

function localDateString(d = new Date()): string {
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

export default function LeaderboardPage() {
  const hoy = localDateString()
  const [fecha, setFecha] = useState(hoy)
  const [escala, setEscala] = useState<Escala | ''>('')
  const [items, setItems] = useState<LeaderboardItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    setError('')
    obtenerLeaderboard(fecha, escala || undefined)
      .then(setItems)
      .catch(() => setError('Error al cargar el ranking'))
      .finally(() => setLoading(false))
  }, [fecha, escala])

  const completados = items.filter(i => i.estado === EstadoEjecucion.COMPLETADO || i.estado == null)
  const abandonados = items.filter(i => i.estado === EstadoEjecucion.ABANDONADO)

  return (
    <div className="relative min-h-screen bg-cover bg-center bg-fixed" style={{ backgroundImage: "url('/bg-opcional-2.png')" }}>
      <div className="absolute inset-0 bg-gray-900/80" />
      <div className="relative max-w-3xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-2 text-gray-50">Ranking del WOD</h1>
      <p className="text-gray-400 text-sm mb-6">Tiempos del día — de menor a mayor</p>

      {/* Filtros */}
      <div className="flex flex-wrap gap-3 items-end mb-6">
        <div>
          <label htmlFor="lb-fecha" className="text-xs text-gray-400 block mb-1">Fecha</label>
          <input
            id="lb-fecha"
            type="date"
            value={fecha}
            onChange={(e) => setFecha(e.target.value)}
            className={inputClass}
          />
        </div>
        <div>
          <label htmlFor="lb-escala" className="text-xs text-gray-400 block mb-1">Categoría</label>
          <select
            id="lb-escala"
            value={escala}
            onChange={(e) => setEscala(e.target.value as Escala | '')}
            className={inputClass}
          >
            <option value="">Todos</option>
            <option value={Escala.RX}>RX</option>
            <option value={Escala.SCALED}>SCALED</option>
            <option value={Escala.ROOKIE}>ROOKIE</option>
          </select>
        </div>
        {(fecha !== hoy || escala !== '') && (
          <button
            onClick={() => { setFecha(hoy); setEscala('') }}
            className="text-xs font-semibold text-white bg-red-600 hover:bg-red-500 focus:outline-none focus:ring-2 focus:ring-red-400 px-3 py-1.5 rounded-lg transition-colors self-end"
          >
            Limpiar filtros
          </button>
        )}
      </div>

      {loading && <p className="text-gray-400">Cargando...</p>}
      {error && <p className="text-red-400">{error}</p>}

      {!loading && items.length === 0 && (
        <div className="bg-gray-800 rounded-xl shadow p-8 text-center text-gray-400">
          No hay registros para esta fecha.
        </div>
      )}

      {completados.length > 0 && (
        <div className="bg-gray-800 rounded-xl shadow overflow-hidden mb-4">
          <table className="w-full text-sm">
            <thead className="bg-gray-700 text-gray-400 uppercase text-xs">
              <tr>
                <th className="px-4 py-3 text-left w-16">Pos.</th>
                <th className="px-4 py-3 text-left">Atleta</th>
                <th className="px-4 py-3 text-center">Categoría</th>
                <th className="px-4 py-3 text-center">Tiempo</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-700">
              {completados.map((item) => {
                const medal = item.posicion ? MEDALS[item.posicion] : null
                const isTop3 = item.posicion != null && item.posicion <= 3
                return (
                  <tr
                    key={`${item.nombre}-${item.completadoEn}`}
                    className={isTop3 ? 'bg-amber-900/30 font-semibold' : 'hover:bg-gray-700'}
                  >
                    <td className="px-4 py-3 text-center text-lg">
                      {medal ?? <span className="text-gray-400 text-sm">{item.posicion}</span>}
                    </td>
                    <td className="px-4 py-3">
                      <span className="text-gray-100">{item.nombre}</span>
                      {item.nota && (
                        <p className="text-xs text-gray-400 font-normal truncate max-w-xs">{item.nota}</p>
                      )}
                    </td>
                    <td className="px-4 py-3 text-center">
                      <span className={`px-2 py-0.5 rounded-full text-xs font-medium ${
                        item.escala === Escala.RX
                          ? 'bg-green-900 text-green-300'
                          : item.escala === Escala.ROOKIE
                          ? 'bg-blue-900 text-blue-300'
                          : 'bg-yellow-900 text-yellow-300'
                      }`}>
                        {item.escala}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-center font-mono text-gray-100">
                      {formatTiempo(item.duracionSegundos)}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      {abandonados.length > 0 && (
        <div className="bg-gray-800 rounded-xl shadow overflow-hidden">
          <div className="px-4 py-2 bg-orange-900/40 text-orange-400 text-xs font-semibold uppercase">
            Abandonados
          </div>
          <table className="w-full text-sm">
            <tbody className="divide-y divide-gray-700">
              {abandonados.map((item) => (
                <tr key={`${item.nombre}-${item.completadoEn}`} className="hover:bg-gray-700 text-gray-400">
                  <td className="px-4 py-3 w-16 text-center">✗</td>
                  <td className="px-4 py-3">{item.nombre}</td>
                  <td className="px-4 py-3 text-center">
                    <span className={`px-2 py-0.5 rounded-full text-xs font-medium ${
                      item.escala === Escala.RX
                        ? 'bg-green-900 text-green-300'
                        : item.escala === Escala.ROOKIE
                        ? 'bg-blue-900 text-blue-300'
                        : 'bg-yellow-900 text-yellow-300'
                    }`}>
                      {item.escala}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-center font-mono text-gray-400">
                    {formatTiempo(item.duracionSegundos)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  </div>
  )
}
