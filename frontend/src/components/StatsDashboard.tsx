import type { StatsData } from '../types/stats'

interface StatsDashboardProps {
  stats: StatsData
}

function MetricCard({ label, value }: { label: string; value: string | number }) {
  return (
    <div className="bg-gray-800 rounded-xl shadow p-4 text-center">
      <p className="text-2xl font-bold text-amber-400">{value}</p>
      <p className="text-sm text-gray-400 mt-1">{label}</p>
    </div>
  )
}

export default function StatsDashboard({ stats }: StatsDashboardProps) {
  return (
    <div className="grid grid-cols-2 gap-4 sm:grid-cols-3">
      <MetricCard label="WODs creados" value={stats.totalWodsCreados} />
      <MetricCard label="Completados totales" value={stats.totalCompletados} />
      <MetricCard label="Tasa de participación" value={`${stats.tasaParticipacionPromedio.toFixed(1)} %`} />
      <MetricCard label="Atleta más activo" value={stats.atletaMasActivo ?? 'Sin datos'} />
      <MetricCard label="WOD más popular" value={stats.wodMasPopular ?? 'Sin datos'} />
    </div>
  )
}
