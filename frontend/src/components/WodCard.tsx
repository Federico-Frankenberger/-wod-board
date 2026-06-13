import type { WodSummary } from '../types/wod'

const tipoColors: Record<string, string> = {
  AMRAP: 'bg-purple-900 text-purple-300',
  EMOM: 'bg-blue-900 text-blue-300',
  FOR_TIME: 'bg-green-900 text-green-300',
  CHIPPER: 'bg-orange-900 text-orange-300',
  TABATA: 'bg-red-900 text-red-300',
  OTRO: 'bg-gray-700 text-gray-300',
}

interface WodCardProps {
  wod: WodSummary
  onEditar?: (wod: WodSummary) => void
  onEliminar?: (id: number) => void
  onVerAsistencia?: (id: number) => void
}

export default function WodCard({ wod, onEditar, onEliminar, onVerAsistencia }: WodCardProps) {
  const colorClass = tipoColors[wod.tipo] ?? 'bg-gray-700 text-gray-300'

  return (
    <div className="bg-gray-800 rounded-xl shadow p-4 flex items-start justify-between gap-4">
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-1">
          <h3 className="font-semibold text-lg truncate text-gray-50">{wod.nombre}</h3>
          <span className={`text-xs font-medium px-2 py-0.5 rounded-full ${colorClass}`}>{wod.tipo}</span>
        </div>
        <p className="text-sm text-gray-400">
          <span>{wod.diaSemana}</span>
          {' · '}
          <span>{wod.fecha}</span>
        </p>
      </div>
      {(onEditar ?? onEliminar ?? onVerAsistencia) && (
        <div className="flex gap-2 shrink-0">
          {onVerAsistencia && (
            <button onClick={() => onVerAsistencia(wod.id)} className="text-sm text-green-400 hover:underline">
              Asistencia
            </button>
          )}
          {onEditar && (
            <button onClick={() => onEditar(wod)} className="text-sm text-amber-400 hover:underline">
              Editar
            </button>
          )}
          {onEliminar && (
            <button onClick={() => onEliminar(wod.id)} className="text-sm text-red-500 hover:underline">
              Eliminar
            </button>
          )}
        </div>
      )}
    </div>
  )
}
