import { useState, useEffect } from 'react'
import { obtenerRankingMensual } from '../api/leaderboard'
import type { RankingMensualItem } from '../types/leaderboard'
import { Escala } from '../types/pizarra'

const MEDALS: Record<number, string> = { 1: '🥇', 2: '🥈', 3: '🥉' }
const MESES = [
  'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
  'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre',
]

function formatPromedio(seg: number | null): string {
  if (seg == null) return '—'
  const m = Math.floor(seg / 60)
  const s = Math.round(seg % 60)
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

const inputClass = 'bg-gray-700 border border-gray-600 text-gray-50 rounded-lg px-3 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-red-500'

export default function RankingMensualPage() {
  const now = new Date()
  const anioDefault = now.getFullYear()
  const mesDefault = now.getMonth() + 1
  const [anio, setAnio] = useState(anioDefault)
  const [mes, setMes] = useState(mesDefault)
  const [escala, setEscala] = useState<Escala | ''>('')
  const [items, setItems] = useState<RankingMensualItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    setError('')
    obtenerRankingMensual(anio, mes, escala || undefined)
      .then(setItems)
      .catch(() => setError('Error al cargar el ranking mensual'))
      .finally(() => setLoading(false))
  }, [anio, mes, escala])

  const anioOpts = Array.from({ length: 3 }, (_, i) => now.getFullYear() - i)

  return (
    <div className="relative min-h-screen bg-cover bg-center bg-fixed" style={{ backgroundImage: "url('/bg-opcional-2.png')" }}>
      <div className="absolute inset-0 bg-gray-900/80" />
      <div className="relative max-w-3xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-2 text-gray-50">Clasificación Mensual</h1>
      <p className="text-gray-400 text-sm mb-6">Puntos acumulados por WOD completado</p>

      {/* Filtros */}
      <div className="flex flex-wrap gap-3 items-end mb-6">
        <div>
          <label className="text-xs text-gray-400 block mb-1">Mes</label>
          <select value={mes} onChange={(e) => setMes(Number(e.target.value))} className={inputClass}>
            {MESES.map((nombre, i) => (
              <option key={i + 1} value={i + 1}>{nombre}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="text-xs text-gray-400 block mb-1">Año</label>
          <select value={anio} onChange={(e) => setAnio(Number(e.target.value))} className={inputClass}>
            {anioOpts.map((a) => (
              <option key={a} value={a}>{a}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="text-xs text-gray-400 block mb-1">Categoría</label>
          <select value={escala} onChange={(e) => setEscala(e.target.value as Escala | '')} className={inputClass}>
            <option value="">Todos</option>
            <option value={Escala.RX}>RX</option>
            <option value={Escala.SCALED}>SCALED</option>
            <option value={Escala.ROOKIE}>ROOKIE</option>
          </select>
        </div>
        {(anio !== anioDefault || mes !== mesDefault || escala !== '') && (
          <button
            onClick={() => { setAnio(anioDefault); setMes(mesDefault); setEscala('') }}
            className="text-xs font-semibold text-white bg-red-600 hover:bg-red-500 focus:outline-none focus:ring-2 focus:ring-red-400 px-3 py-1.5 rounded-lg transition-colors"
          >
            Limpiar filtros
          </button>
        )}
      </div>

      {/* Podio top 3 */}
      {items.length >= 1 && (
        <div className="flex justify-center gap-4 mb-8">
          {[items[1], items[0], items[2]].map((item, idx) => {
            if (!item) return <div key={idx} className="w-24" />
            const medals = ['🥈', '🥇', '🥉']
            const heights = ['h-24', 'h-32', 'h-20']
            const podiumColors = ['bg-gray-400', 'bg-yellow-400', 'bg-amber-700']
            return (
              <div key={item.nombre} className="flex flex-col items-center">
                <span className="text-2xl mb-1">{medals[idx]}</span>
                <div className={`${heights[idx]} w-24 rounded-t-lg flex flex-col items-center justify-end pb-2 ${podiumColors[idx]}`}>
                  <span className="text-xs font-bold text-white">{item.puntos} pts</span>
                </div>
                <p className="text-xs font-medium mt-1 text-center max-w-[6rem] truncate text-gray-200">{item.nombre}</p>
              </div>
            )
          })}
        </div>
      )}

      {loading && <p className="text-gray-400">Cargando...</p>}
      {error && <p className="text-red-400">{error}</p>}

      {!loading && items.length === 0 && (
        <div className="bg-gray-800 rounded-xl shadow p-8 text-center text-gray-400">
          No hay datos para {MESES[mes - 1]} {anio}.
        </div>
      )}

      {items.length > 0 && (
        <div className="bg-gray-800 rounded-xl shadow overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-700 text-gray-400 uppercase text-xs">
              <tr>
                <th className="px-4 py-3 text-left w-16">Pos.</th>
                <th className="px-4 py-3 text-left">Atleta</th>
                <th className="px-4 py-3 text-center">Cat.</th>
                <th className="px-4 py-3 text-center">Puntos</th>
                <th className="px-4 py-3 text-center">WODs</th>
                <th className="px-4 py-3 text-center">Prom. tiempo</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-700">
              {items.map((item) => {
                const medal = MEDALS[item.posicion]
                const isTop3 = item.posicion <= 3
                return (
                  <tr
                    key={item.nombre}
                    className={isTop3 ? 'bg-amber-900/30 font-semibold' : 'hover:bg-gray-700'}
                  >
                    <td className="px-4 py-3 text-center text-lg">
                      {medal ?? <span className="text-gray-400 text-sm">{item.posicion}</span>}
                    </td>
                    <td className="px-4 py-3 text-gray-100">{item.nombre}</td>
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
                    <td className="px-4 py-3 text-center font-bold text-amber-400">{item.puntos}</td>
                    <td className="px-4 py-3 text-center text-gray-400">{item.wodsCompletados}</td>
                    <td className="px-4 py-3 text-center font-mono text-gray-400">
                      {formatPromedio(item.promedioDuracionSegundos)}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      <p className="text-xs text-gray-400 mt-4">
        Puntos por posición: 1° = 10 · 2° = 8 · 3° = 6 · 4° = 5 · 5° = 4 · 6° = 3 · 7° = 2 · resto = 1
      </p>
    </div>
  </div>
  )
}
