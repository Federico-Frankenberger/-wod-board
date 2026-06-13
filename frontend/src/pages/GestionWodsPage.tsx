import { useState, useEffect, useCallback } from 'react'
import WodCard from '../components/WodCard'
import WodForm from '../components/WodForm'
import AsistenciaList from '../components/AsistenciaList'
import { listarWods, crearWod, obtenerWod, actualizarWod, eliminarWod } from '../api/wods'
import type { WodSummary, WodRequest, Wod } from '../types/wod'

type FormMode = 'none' | 'create' | 'edit'

export default function GestionWodsPage() {
  const [wods, setWods] = useState<WodSummary[]>([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [formMode, setFormMode] = useState<FormMode>('none')
  const [editValues, setEditValues] = useState<WodRequest | undefined>()
  const [editId, setEditId] = useState<number | null>(null)
  const [asistenciaWodId, setAsistenciaWodId] = useState<number | null>(null)
  const [asistenciaWodNombre, setAsistenciaWodNombre] = useState('')

  const cargar = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      setWods(await listarWods())
    } catch {
      setError('Error al cargar los WODs')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void cargar()
  }, [cargar])

  const handleEditar = async (wod: WodSummary) => {
    try {
      const detalle: Wod = await obtenerWod(wod.id)
      setEditValues({
        nombre: detalle.nombre,
        descripcion: detalle.descripcion,
        diaSemana: detalle.diaSemana,
        fecha: detalle.fecha,
        tipo: detalle.tipo,
        bloques: detalle.bloques.map((b) => ({
          nombre: b.nombre,
          tipo: b.tipo,
          descripcion: b.descripcion,
          observaciones: b.observaciones,
        })),
      })
      setEditId(wod.id)
      setFormMode('edit')
    } catch {
      alert('No se pudo cargar el WOD para editar')
    }
  }

  const handleEliminar = async (id: number) => {
    if (!window.confirm('¿Eliminar este WOD? Se eliminarán también los registros de completado.')) return
    try {
      await eliminarWod(id)
      await cargar()
    } catch {
      alert('Error al eliminar el WOD')
    }
  }

  const handleSubmit = async (req: WodRequest) => {
    setSaving(true)
    try {
      if (formMode === 'edit' && editId !== null) {
        await actualizarWod(editId, req)
      } else {
        await crearWod(req)
      }
      setFormMode('none')
      setEditValues(undefined)
      setEditId(null)
      await cargar()
    } catch {
      alert('Error al guardar el WOD')
    } finally {
      setSaving(false)
    }
  }

  const handleCancel = () => {
    setFormMode('none')
    setEditValues(undefined)
    setEditId(null)
  }

  const handleVerAsistencia = (id: number) => {
    const wod = wods.find((w) => w.id === id)
    setAsistenciaWodNombre(wod?.nombre ?? '')
    setAsistenciaWodId(id)
  }

  return (
    <div className="relative min-h-screen bg-cover bg-center bg-fixed" style={{ backgroundImage: "url('/bg-opcional-3.png')" }}>
      <div className="absolute inset-0 bg-gray-900/80" />
      <div className="relative max-w-2xl mx-auto p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-50">Gestión de WODs</h1>
        {formMode === 'none' && (
          <button
            onClick={() => setFormMode('create')}
            className="bg-red-500 text-white px-4 py-2 rounded-lg text-sm hover:bg-red-600"
          >
            Nuevo WOD
          </button>
        )}
      </div>

      {formMode !== 'none' && (
        <div className="bg-gray-800 rounded-xl shadow p-6 mb-6">
          <h2 className="font-semibold mb-4 text-gray-50">{formMode === 'create' ? 'Nuevo WOD' : 'Editar WOD'}</h2>
          <WodForm
            initialValues={editValues}
            onSubmit={handleSubmit}
            onCancel={handleCancel}
            loading={saving}
          />
        </div>
      )}

      {loading && <p className="text-gray-400">Cargando...</p>}
      {error && <p className="text-red-400">{error}</p>}
      {!loading && wods.length === 0 && (
        <p className="text-gray-400">No hay WODs registrados aún</p>
      )}
      <div className="space-y-3">
        {wods.map((wod) => (
          <WodCard
            key={wod.id}
            wod={wod}
            onEditar={handleEditar}
            onEliminar={handleEliminar}
            onVerAsistencia={handleVerAsistencia}
          />
        ))}
      </div>

      {asistenciaWodId !== null && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50" onClick={() => setAsistenciaWodId(null)}>
          <div className="bg-gray-800 rounded-xl shadow-xl p-6 w-full max-w-md mx-4" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-3">
              <h2 className="font-semibold text-lg text-gray-50">Asistencia — {asistenciaWodNombre}</h2>
              <button onClick={() => setAsistenciaWodId(null)} className="text-gray-400 hover:text-gray-200 text-xl leading-none">&times;</button>
            </div>
            <AsistenciaList wodId={asistenciaWodId} />
          </div>
        </div>
      )}
    </div>
  </div>
  )
}
