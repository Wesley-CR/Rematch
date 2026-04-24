import { Link, useNavigate } from 'react-router-dom'
import { LogOut, LogIn } from 'lucide-react'
import { useAuth } from '@/context/AuthContext'
import { RoleBadge } from '@/components/ui/RoleBadge'

export function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = async () => {
    await logout()
    navigate('/login')
  }

  return (
    <nav className="sticky top-0 z-40 border-b border-border bg-bg/80 backdrop-blur-md">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3">
        <div className="flex items-center gap-8">
          <Link to="/" className="text-2xl font-bold text-accent tracking-tight">
            REMATCH
          </Link>
          <div className="flex items-center gap-4">
            <Link
              to="/torneos"
              className="text-sm text-text-muted transition-colors hover:text-text"
            >
              Torneos
            </Link>
            <Link
              to="/equipos"
              className="text-sm text-text-muted transition-colors hover:text-text"
            >
              Equipos
            </Link>
          </div>
        </div>

        <div className="flex items-center gap-3">
          {user ? (
            <>
              <span className="text-sm text-text-muted">{user.username}</span>
              <RoleBadge rol={user.rol} />
              <button
                onClick={handleLogout}
                className="flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-sm text-text-muted transition-all duration-200 hover:border-accent/40 hover:text-accent"
              >
                <LogOut className="h-3.5 w-3.5" />
                Cerrar Sesión
              </button>
            </>
          ) : (
            <Link
              to="/login"
              className="flex items-center gap-1.5 rounded-lg bg-accent px-3 py-1.5 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover"
            >
              <LogIn className="h-3.5 w-3.5" />
              Iniciar Sesión
            </Link>
          )}
        </div>
      </div>
    </nav>
  )
}
