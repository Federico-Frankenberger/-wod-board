import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { Rol } from '../types'
import axios from 'axios'

export default function RegistroPage() {
  const { registro } = useAuth()
  const [nombre, setNombre] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [rol, setRol] = useState<Rol>(Rol.ATLETA)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    if (!nombre || !email || !password) {
      setError('Todos los campos son requeridos')
      return
    }
    setError('')
    setLoading(true)
    try {
      await registro({ nombre, email, password, rol })
    } catch (err: unknown) {
      if (axios.isAxiosError(err) && err.response?.status === 409) {
        setError('Este email ya está registrado')
      } else {
        setError('Error al registrarse. Intente nuevamente.')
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
        <h1 className="text-2xl font-bold text-center mb-6 text-gray-50">Crear cuenta</h1>
        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div>
            <label className="block text-sm font-medium mb-1 text-gray-200" htmlFor="nombre">Nombre</label>
            <input
              id="nombre"
              type="text"
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              className={inputClass}
            />
          </div>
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
              autoComplete="new-password"
            />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1 text-gray-200" htmlFor="rol">Rol</label>
            <select
              id="rol"
              value={rol}
              onChange={(e) => setRol(e.target.value as Rol)}
              className={inputClass}
            >
              <option value={Rol.ATLETA}>Atleta</option>
              <option value={Rol.COACH}>Coach</option>
            </select>
          </div>
          {error && <p className="text-red-400 text-sm">{error}</p>}
          <button
            type="submit"
            disabled={loading}
            className="w-full bg-red-500 text-white rounded-lg py-2 font-medium hover:bg-red-600 disabled:opacity-50"
          >
            {loading ? 'Registrando...' : 'Registrarse'}
          </button>
        </form>
        <p className="text-sm text-center mt-4 text-gray-400">
          ¿Ya tenés cuenta?{' '}
          <Link to="/login" className="text-red-400 hover:underline">Iniciá sesión</Link>
        </p>
      </div>
    </div>
  )
}
