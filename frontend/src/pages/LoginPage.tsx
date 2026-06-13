import { useState, type FormEvent } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { Rol } from '../types'
import axios from 'axios'

export default function LoginPage() {
  const { loginWithCredentials, usuario } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (usuario) {
    navigate(usuario.rol === Rol.COACH ? '/gestion' : '/pizarra', { replace: true })
    return null
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    if (!email || !password) {
      setError('Email y contraseña son requeridos')
      return
    }
    setError('')
    setLoading(true)
    try {
      await loginWithCredentials({ email, password })
    } catch (err: unknown) {
      if (axios.isAxiosError(err) && err.response?.status === 401) {
        setError('Credenciales incorrectas')
      } else {
        setError('Error al iniciar sesión. Intente nuevamente.')
      }
    } finally {
      setLoading(false)
    }
  }

  const inputClass = 'w-full bg-gray-700 border border-gray-600 text-gray-50 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-red-500'

  return (
    <div className="min-h-screen flex items-center justify-center relative bg-cover bg-center" style={{ backgroundImage: "url('/bg-login.png')" }}>
      <div className="absolute inset-0 bg-gray-900/70" />
      <div className="relative z-10 w-full max-w-md bg-gray-800/90 backdrop-blur-sm rounded-xl shadow-2xl p-8">
        <h1 className="text-2xl font-bold text-center mb-6 text-gray-50 tracking-widest">WOD BOARD</h1>
        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div>
            <label className="block text-sm font-medium mb-1 text-gray-200" htmlFor="email">Email</label>
            <input
              id="email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className={inputClass}
              autoComplete="email"
            />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1 text-gray-200" htmlFor="password">Contraseña</label>
            <input
              id="password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className={inputClass}
              autoComplete="current-password"
            />
          </div>
          {error && <p className="text-red-400 text-sm">{error}</p>}
          <button
            type="submit"
            disabled={loading}
            className="w-full bg-red-500 text-white rounded-lg py-2 font-medium hover:bg-red-600 disabled:opacity-50"
          >
            {loading ? 'Ingresando...' : 'Ingresar'}
          </button>
        </form>
        <p className="text-sm text-center mt-4 text-gray-400">
          ¿No tenés cuenta?{' '}
          <Link to="/registro" className="text-red-400 hover:underline">Registrate</Link>
        </p>
      </div>
    </div>
  )
}
