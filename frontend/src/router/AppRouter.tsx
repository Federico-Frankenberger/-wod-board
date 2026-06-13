import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { Rol } from '../types'
import { ProtectedRoute } from './ProtectedRoute'
import NavBar from '../components/NavBar'
import LoginPage from '../pages/LoginPage'
import RegistroPage from '../pages/RegistroPage'
import PizarraPage from '../pages/PizarraPage'
import GestionWodsPage from '../pages/GestionWodsPage'
import HistorialPage from '../pages/HistorialPage'
import StatsPage from '../pages/StatsPage'
import SemanaPage from '../pages/SemanaPage'
import LeaderboardPage from '../pages/LeaderboardPage'
import RankingMensualPage from '../pages/RankingMensualPage'

function RoleHome() {
  const { usuario } = useAuth()
  if (!usuario) return <Navigate to="/login" replace />
  return <Navigate to={usuario.rol === Rol.COACH ? '/gestion' : '/pizarra'} replace />
}

export function AppRouter() {
  return (
    <BrowserRouter>
      <NavBar />
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/registro" element={<RegistroPage />} />
        <Route path="/" element={<RoleHome />} />
        <Route
          path="/pizarra"
          element={
            <ProtectedRoute allowedRoles={[Rol.ATLETA]}>
              <PizarraPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/gestion"
          element={
            <ProtectedRoute allowedRoles={[Rol.COACH]}>
              <GestionWodsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/historial"
          element={
            <ProtectedRoute allowedRoles={[Rol.ATLETA]}>
              <HistorialPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/stats"
          element={
            <ProtectedRoute allowedRoles={[Rol.COACH]}>
              <StatsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/semana"
          element={
            <ProtectedRoute allowedRoles={[Rol.COACH, Rol.ATLETA]}>
              <SemanaPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/leaderboard"
          element={
            <ProtectedRoute allowedRoles={[Rol.COACH, Rol.ATLETA]}>
              <LeaderboardPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/ranking-mensual"
          element={
            <ProtectedRoute allowedRoles={[Rol.COACH, Rol.ATLETA]}>
              <RankingMensualPage />
            </ProtectedRoute>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
