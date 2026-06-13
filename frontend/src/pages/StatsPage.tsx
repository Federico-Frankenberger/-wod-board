import { useState, useEffect } from 'react'
import { obtenerStats, obtenerStatsPorWod } from '../api/stats'
import StatsDashboard from '../components/StatsDashboard'
import type { StatsData, WodStatDetalle } from '../types/stats'

export default function StatsPage() {
  const [stats, setStats] = useState<StatsData | null>(null)
  const [porWod, setPorWod] = useState<WodStatDetalle[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([obtenerStats(), obtenerStatsPorWod()])
      .then(([resumen, detalle]) => {
        setStats(resumen)
        setPorWod(detalle)
      })
      .catch(() => setError('Error al cargar las estadísticas'))
      .finally(() => setLoading(false))
  }, [])

  return (
    <div className="max-w-3xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-6 text-gray-50">Estadísticas del Box</h1>
      {loading && <p className="text-gray-400">Cargando...</p>}
      {error && <p className="text-red-400">{error}</p>}
      {stats && <StatsDashboard stats={stats} />}

      {porWod.length > 0 && (
        <div className="mt-8">
          <h2 className="text-xl font-semibold mb-4 text-gray-50">Estadísticas por WOD</h2>
          <div className="bg-gray-800 rounded-xl shadow overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-gray-700 text-gray-400 uppercase text-xs">
                <tr>
                  <th className="px-4 py-3 text-left">WOD</th>
                  <th className="px-4 py-3 text-left">Fecha</th>
                  <th className="px-4 py-3 text-center">Total</th>
                  <th className="px-4 py-3 text-center">RX</th>
                  <th className="px-4 py-3 text-center">Scaled</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-700">
                {porWod.map((w) => (
                  <tr key={w.id} className="hover:bg-gray-700">
                    <td className="px-4 py-3 font-medium text-gray-100">{w.nombre}</td>
                    <td className="px-4 py-3 text-gray-400">{w.fecha}</td>
                    <td className="px-4 py-3 text-center font-semibold text-gray-100">{w.totalCompletados}</td>
                    <td className="px-4 py-3 text-center">
                      {w.cantidadRX > 0 ? (
                        <span className="bg-green-900 text-green-300 px-2 py-0.5 rounded-full font-medium">
                          {w.cantidadRX}
                        </span>
                      ) : (
                        <span className="text-gray-600">—</span>
                      )}
                    </td>
                    <td className="px-4 py-3 text-center">
                      {w.cantidadScaled > 0 ? (
                        <span className="bg-yellow-900 text-yellow-300 px-2 py-0.5 rounded-full font-medium">
                          {w.cantidadScaled}
                        </span>
                      ) : (
                        <span className="text-gray-600">—</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}
