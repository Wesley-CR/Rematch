import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Gamepad2, Calendar, Trophy, Plus, ArrowUpDown } from 'lucide-react'
import { useTorneos } from '@/hooks/useTorneos'
import { useAuth } from '@/context/AuthContext'
import { StatusBadge } from '@/components/ui/StatusBadge'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { EmptyState } from '@/components/ui/EmptyState'
import type { TorneoEstado } from '@/types'

const ESTADO_LABELS: Record<TorneoEstado, string> = {
  BORRADOR: 'Borrador',
  INSCRIPCIONES_ABIERTAS: 'Inscripciones',
  LISTO_PARA_INICIAR: 'Listo',
  EN_CURSO: 'En curso',
  FINALIZADO: 'Finalizado',
  PREMIOS_DISTRIBUIDOS: 'Premios',
}

export default function Torneos() {
  const { data, isLoading, error, fetchNextPage, hasNextPage, isFetchingNextPage } = useTorneos()
  const { user } = useAuth()
  const [estadoFiltro, setEstadoFiltro] = useState<TorneoEstado | 'TODOS'>('TODOS')
  const [sortDesc, setSortDesc] = useState(true)

  if (isLoading) return <LoadingSpinner className="py-24" />
  if (error) return (
    <div className="rounded-lg border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-400">
      Error al cargar torneos.
    </div>
  )

  const allTorneos = data?.pages.flatMap((p) => p.content) ?? []
  const filtered = allTorneos
    .filter((t) => estadoFiltro === 'TODOS' || t.estado === estadoFiltro)
    .sort((a, b) => {
      const diff = new Date(a.fechaInicio).getTime() - new Date(b.fechaInicio).getTime()
      return sortDesc ? -diff : diff
    })

  return (
    <div>
      <div className="mb-6 flex items-center justify-between">
        <h1 className="text-2xl font-bold text-text">Torneos</h1>
        {user?.rol === 'ORGANIZADOR' && (
          <Link
            to="/torneos/nuevo"
            className="flex items-center gap-2 rounded-lg bg-accent px-4 py-2 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover"
          >
            <Plus className="h-4 w-4" />
            Nuevo torneo
          </Link>
        )}
      </div>

      {/* Filters */}
      <div className="mb-5 flex flex-wrap items-center gap-2">
        <button
          onClick={() => setEstadoFiltro('TODOS')}
          className={`rounded-full px-3 py-1 text-xs font-medium transition-all duration-150 ${
            estadoFiltro === 'TODOS'
              ? 'bg-accent text-black'
              : 'border border-border text-text-muted hover:border-accent/40 hover:text-text'
          }`}
        >
          Todos
        </button>
        {(Object.keys(ESTADO_LABELS) as TorneoEstado[]).map((e) => (
          <button
            key={e}
            onClick={() => setEstadoFiltro(e)}
            className={`rounded-full px-3 py-1 text-xs font-medium transition-all duration-150 ${
              estadoFiltro === e
                ? 'bg-accent text-black'
                : 'border border-border text-text-muted hover:border-accent/40 hover:text-text'
            }`}
          >
            {ESTADO_LABELS[e]}
          </button>
        ))}
        <button
          onClick={() => setSortDesc((v) => !v)}
          className="ml-auto flex items-center gap-1.5 rounded-lg border border-border px-3 py-1 text-xs text-text-muted hover:border-accent/40 hover:text-text transition-all duration-150"
        >
          <ArrowUpDown className="h-3 w-3" />
          {sortDesc ? 'Más reciente' : 'Más antiguo'}
        </button>
      </div>

      {filtered.length === 0 ? (
        <EmptyState
          title="Sin resultados"
          description={estadoFiltro === 'TODOS' ? 'No hay torneos creados.' : `No hay torneos en estado "${ESTADO_LABELS[estadoFiltro as TorneoEstado]}".`}
          icon={<Trophy className="h-12 w-12" />}
        />
      ) : (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {filtered.map((torneo) => (

            <div
              key={torneo.id}
              className="group rounded-xl border border-border bg-bg-card p-5 transition-all duration-200 hover:border-accent/40 hover:shadow-[0_0_0_1px_#00d4d4]"
            >
              <div className="mb-3 flex items-start justify-between gap-2">
                <h2 className="font-semibold text-text leading-tight">{torneo.nombre}</h2>
                <StatusBadge estado={torneo.estado} />
              </div>

              <div className="space-y-2 text-sm text-text-muted">
                <div className="flex items-center gap-2">
                  <Gamepad2 className="h-3.5 w-3.5 shrink-0" />
                  <span>{torneo.videojuego}</span>
                </div>
                <div className="flex items-center gap-2">
                  <Calendar className="h-3.5 w-3.5 shrink-0" />
                  <span>
                    {new Date(torneo.fechaInicio).toLocaleDateString('es-AR')} —{' '}
                    {new Date(torneo.fechaFin).toLocaleDateString('es-AR')}
                  </span>
                </div>
                {torneo.prizePoolTotal > 0 && (
                  <div className="flex items-center gap-2">
                    <Trophy className="h-3.5 w-3.5 shrink-0 text-accent" />
                    <span className="text-accent font-medium">
                      ${torneo.prizePoolTotal.toLocaleString()}
                    </span>
                  </div>
                )}
                {torneo.maxEquipos && (
                  <div className="flex items-center gap-2">
                    <span className="text-text-faint">Equipos:</span>
                    <span>{torneo.equiposInscritos ?? 0} / {torneo.maxEquipos}</span>
                  </div>
                )}
              </div>

              <div className="mt-4 pt-4 border-t border-border">
                <Link
                  to={`/torneos/${torneo.id}`}
                  className="block w-full rounded-lg border border-accent/40 py-1.5 text-center text-sm text-accent transition-all duration-200 hover:bg-accent/10"
                >
                  Ver detalle
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}

      {hasNextPage && (
        <div className="mt-6 flex justify-center">
          <button
            onClick={() => fetchNextPage()}
            disabled={isFetchingNextPage}
            className="rounded-lg border border-border px-6 py-2 text-sm text-text-muted transition-all duration-150 hover:border-accent/40 hover:text-text disabled:opacity-50"
          >
            {isFetchingNextPage ? 'Cargando...' : 'Cargar más'}
          </button>
        </div>
      )}
    </div>
  )
}
