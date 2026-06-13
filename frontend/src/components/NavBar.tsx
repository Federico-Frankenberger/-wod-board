import { NavLink } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { Rol } from '../types'

export default function NavBar() {
  const { usuario, logout } = useAuth()
  if (!usuario) return null

  const isCoach = usuario.rol === Rol.COACH
  const linkClass = ({ isActive }: { isActive: boolean }) =>
    `text-sm px-3 py-1.5 rounded-lg ${isActive ? 'bg-red-600 text-white font-medium' : 'text-gray-400 hover:bg-gray-800'}`

  return (
    <nav className="bg-gray-900 border-b border-gray-700 px-4 py-3 flex items-center justify-between">
      <div className="flex items-center gap-1">
        <span className="font-bold text-gray-50 mr-4">WOD Board</span>
        {isCoach ? (
          <>
            <NavLink to="/gestion" className={linkClass}>Gestión</NavLink>
            <NavLink to="/stats" className={linkClass}>Estadísticas</NavLink>
          </>
        ) : (
          <>
            <NavLink to="/pizarra" className={linkClass}>Pizarra</NavLink>
            <NavLink to="/historial" className={linkClass}>Mi Historial</NavLink>
          </>
        )}
        <NavLink to="/semana" className={linkClass}>Semana</NavLink>
        <NavLink to="/leaderboard" className={linkClass}>Ranking</NavLink>
        <NavLink to="/ranking-mensual" className={linkClass}>Mensual</NavLink>
      </div>
      <div className="flex items-center gap-3">
        <span className="text-xs text-gray-400">{usuario.nombre} · {usuario.rol}</span>
        <button onClick={logout} className="text-sm text-gray-400 hover:text-gray-200">
          Cerrar sesión
        </button>
      </div>
    </nav>
  )
}
