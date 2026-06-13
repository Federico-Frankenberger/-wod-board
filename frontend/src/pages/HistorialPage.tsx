import { useState, useEffect, useMemo } from 'react'
import { obtenerHistorial } from '../api/historial'
import HistorialList from '../components/HistorialList'
import type { HistorialItem } from '../types/historial'

const PAGE_SIZE = 10

const MESES = [
  'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
  'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre',
]

const selectClass = 'bg-gray-700 border border-gray-600 text-gray-50 rounded-lg px-3 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-red-500'

export default function HistorialPage() {
  const [items, setItems] = useState<HistorialItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [filtroAnio, setFiltroAnio] = useState<string>('')
  const [filtroMes, setFiltroMes] = useState<string>('')
  const [filtroDia, setFiltroDia] = useState<string>('')
  const [pagina, setPagina] = useState(1)

  useEffect(() => {
    obtenerHistorial()
      .then(setItems)
      .catch(() => setError('Error al cargar el historial'))
      .finally(() => setLoading(false))
  }, [])

  const aniosDisponibles = useMemo(() => {
    const set = new Set(items.map(i => i.fechaWod.slice(0, 4)))
    return [...set].sort((a, b) => b.localeCompare(a))
  }, [items])

  const mesesDisponibles = useMemo(() => {
    if (!filtroAnio) return []
    const set = new Set(
      items
        .filter(i => i.fechaWod.startsWith(filtroAnio))
        .map(i => i.fechaWod.slice(5, 7))
    )
    return [...set].sort()
  }, [items, filtroAnio])

  const diasDisponibles = useMemo(() => {
    if (!filtroAnio || !filtroMes) return []
    const prefix = `${filtroAnio}-${filtroMes}`
    const set = new Set(
      items
        .filter(i => i.fechaWod.startsWith(prefix))
        .map(i => i.fechaWod.slice(8, 10))
    )
    return [...set].sort()
  }, [items, filtroAnio, filtroMes])

  const itemsFiltrados = useMemo(() => {
    return items.filter(i => {
      if (filtroAnio && !i.fechaWod.startsWith(filtroAnio)) return false
      if (filtroMes && i.fechaWod.slice(5, 7) !== filtroMes) return false
      if (filtroDia && i.fechaWod.slice(8, 10) !== filtroDia) return false
      return true
    })
  }, [items, filtroAnio, filtroMes, filtroDia])

  const totalPaginas = Math.max(1, Math.ceil(itemsFiltrados.length / PAGE_SIZE))
  const itemsPagina = itemsFiltrados.slice((pagina - 1) * PAGE_SIZE, pagina * PAGE_SIZE)

  const handleAnio = (v: string) => {
    setFiltroAnio(v)
    setFiltroMes('')
    setFiltroDia('')
    setPagina(1)
  }
  const handleMes = (v: string) => {
    setFiltroMes(v)
    setFiltroDia('')
    setPagina(1)
  }
  const handleDia = (v: string) => {
    setFiltroDia(v)
    setPagina(1)
  }
  const limpiarFiltros = () => {
    setFiltroAnio('')
    setFiltroMes('')
    setFiltroDia('')
    setPagina(1)
  }

  const hayFiltros = filtroAnio || filtroMes || filtroDia

  return (
    <div className="relative min-h-screen bg-cover bg-center bg-fixed" style={{ backgroundImage: "url('/bg-opcional-3.png')" }}>
      <div className="absolute inset-0 bg-gray-900/80" />
      <div className="relative max-w-2xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-6 text-gray-50">Mi Historial</h1>

      {/* Filtros */}
      {!loading && items.length > 0 && (
        <div className="bg-gray-800 rounded-xl p-4 mb-4 flex flex-wrap gap-3 items-end">
          <div>
            <label className="block text-xs text-gray-400 mb-1">Año</label>
            <select value={filtroAnio} onChange={e => handleAnio(e.target.value)} className={selectClass}>
              <option value="">Todos</option>
              {aniosDisponibles.map(a => (
                <option key={a} value={a}>{a}</option>
              ))}
            </select>
          </div>
          {filtroAnio && (
            <div>
              <label className="block text-xs text-gray-400 mb-1">Mes</label>
              <select value={filtroMes} onChange={e => handleMes(e.target.value)} className={selectClass}>
                <option value="">Todos</option>
                {mesesDisponibles.map(m => (
                  <option key={m} value={m}>{MESES[parseInt(m) - 1]}</option>
                ))}
              </select>
            </div>
          )}
          {filtroAnio && filtroMes && (
            <div>
              <label className="block text-xs text-gray-400 mb-1">Día</label>
              <select value={filtroDia} onChange={e => handleDia(e.target.value)} className={selectClass}>
                <option value="">Todos</option>
                {diasDisponibles.map(d => (
                  <option key={d} value={d}>{parseInt(d)}</option>
                ))}
              </select>
            </div>
          )}
          {hayFiltros && (
            <button
              onClick={limpiarFiltros}
              className="text-xs font-semibold text-white bg-red-600 hover:bg-red-500 focus:outline-none focus:ring-2 focus:ring-red-400 px-3 py-1.5 rounded-lg transition-colors"
            >
              Limpiar filtros
            </button>
          )}
          <span className="text-xs text-gray-500 ml-auto self-center">
            {itemsFiltrados.length} registro{itemsFiltrados.length !== 1 ? 's' : ''}
          </span>
        </div>
      )}

      {loading && <p className="text-gray-400">Cargando...</p>}
      {error && <p className="text-red-400">{error}</p>}
      {!loading && items.length === 0 && !error && (
        <p className="text-gray-400">Aún no completaste ningún WOD</p>
      )}
      {!loading && itemsFiltrados.length === 0 && items.length > 0 && (
        <p className="text-gray-400">No hay registros para el filtro seleccionado.</p>
      )}
      {!loading && itemsPagina.length > 0 && <HistorialList items={itemsPagina} />}

      {/* Paginación */}
      {!loading && totalPaginas > 1 && (
        <div className="flex items-center justify-center gap-3 mt-6">
          <button
            onClick={() => setPagina(p => Math.max(1, p - 1))}
            disabled={pagina === 1}
            className="px-3 py-1.5 text-sm rounded-lg border border-gray-600 text-gray-300 hover:bg-gray-700 disabled:opacity-40 disabled:cursor-not-allowed"
          >
            ← Anterior
          </button>
          <span className="text-sm text-gray-400">
            {pagina} / {totalPaginas}
          </span>
          <button
            onClick={() => setPagina(p => Math.min(totalPaginas, p + 1))}
            disabled={pagina === totalPaginas}
            className="px-3 py-1.5 text-sm rounded-lg border border-gray-600 text-gray-300 hover:bg-gray-700 disabled:opacity-40 disabled:cursor-not-allowed"
          >
            Siguiente →
          </button>
        </div>
      )}
    </div>
  </div>
  )
}
