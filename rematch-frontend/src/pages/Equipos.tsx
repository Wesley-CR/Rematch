import { Link } from 'react-router-dom'
import { Gamepad2, Plus, Users } from 'lucide-react'
import { useEquipos } from '@/hooks/useEquipos'
import { useAuth } from '@/context/AuthContext'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { EmptyState } from '@/components/ui/EmptyState'

export default function Equipos() {
  const { data: equipos, isLoading, error } = useEquipos()
  const { user } = useAuth()

  if (isLoading) return <LoadingSpinner className="py-24" />
  if (error) return (
    <div className="rounded-lg border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-400">
      Error al cargar equipos.
    </div>
  )

  return (
    <div>
      <div className="mb-6 flex items-center justify-between">
        <h1 className="text-2xl font-bold text-text">Equipos</h1>
        {user?.rol === 'ORGANIZADOR' && (
          <Link
            to="/equipos/nuevo"
            className="flex items-center gap-2 rounded-lg bg-accent px-4 py-2 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover"
          >
            <Plus className="h-4 w-4" />
            Nuevo equipo
          </Link>
        )}
      </div>

      {!equipos || equipos.length === 0 ? (
        <EmptyState
          title="No hay equipos"
          description="Todavía no se creó ningún equipo."
          icon={<Users className="h-12 w-12" />}
        />
      ) : (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {equipos.map((equipo) => (
            <Link
              key={equipo.id}
              to={`/equipos/${equipo.id}`}
              className="group rounded-xl border border-border bg-bg-card p-5 transition-all duration-200 hover:border-accent/40 hover:shadow-[0_0_0_1px_#00d4d4]"
            >
              <h2 className="mb-3 font-semibold text-text">{equipo.nombre}</h2>
              <div className="space-y-2 text-sm text-text-muted">
                <div className="flex items-center gap-2">
                  <Gamepad2 className="h-3.5 w-3.5 shrink-0" />
                  <span>{equipo.videojuego}</span>
                </div>
                {equipo.organizacion && (
                  <div className="flex items-center gap-2">
                    <span className="text-text-faint">Org:</span>
                    <span>{equipo.organizacion}</span>
                  </div>
                )}
                <div className="flex items-center gap-2">
                  <span className={`rounded-full px-2 py-0.5 text-xs border ${
                    equipo.estado === 'ACTIVO'
                      ? 'bg-green-500/10 text-green-400 border-green-500/30'
                      : equipo.estado === 'DESCALIFICADO'
                      ? 'bg-red-500/10 text-red-400 border-red-500/30'
                      : 'bg-text-faint/20 text-text-muted border-text-faint/30'
                  }`}>
                    {equipo.estado}
                  </span>
                </div>
                <div className="text-text-faint text-xs">
                  Creado: {new Date(equipo.fechaCreacion).toLocaleDateString('es-AR')}
                </div>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  )
}
