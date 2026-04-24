import { useParams } from 'react-router-dom'
import { useJugador } from '@/hooks/useEquipos'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'

function Avatar({ nickname }: { nickname: string }) {
  const initials = nickname.slice(0, 2).toUpperCase()
  return (
    <div className="flex h-20 w-20 items-center justify-center rounded-full bg-accent/10 border border-accent/30 text-accent text-2xl font-bold">
      {initials}
    </div>
  )
}

export default function JugadorDetalle() {
  const { id } = useParams<{ id: string }>()
  const { data: jugador, isLoading, error } = useJugador(Number(id))

  if (isLoading) return <LoadingSpinner className="py-24" />
  if (error || !jugador) return (
    <div className="rounded-lg border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-400">
      Jugador no encontrado.
    </div>
  )

  const hasStats = jugador.kda !== undefined || jugador.torneosParticipados !== undefined || jugador.partidasJugadas !== undefined

  return (
    <div className="max-w-2xl mx-auto">
      <div className="rounded-xl border border-border bg-bg-card p-6">
        <div className="flex items-center gap-5 mb-6">
          <Avatar nickname={jugador.nickname} />
          <div>
            <h1 className="text-2xl font-bold text-text">{jugador.nickname}</h1>
            {jugador.nombreReal && <p className="text-text-muted">{jugador.nombreReal}</p>}
            <div className="mt-1 flex gap-3 text-sm">
              {jugador.pais && <span className="text-text-muted">{jugador.pais}</span>}
              <span className={`rounded-full px-2 py-0.5 text-xs border ${
                jugador.estado === 'ACTIVO'
                  ? 'bg-green-500/10 text-green-400 border-green-500/30'
                  : jugador.estado === 'SUSPENDIDO'
                  ? 'bg-red-500/10 text-red-400 border-red-500/30'
                  : 'bg-text-faint/20 text-text-muted border-text-faint/30'
              }`}>{jugador.estado}</span>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-2 gap-4 text-sm sm:grid-cols-3 border-t border-border pt-5">
          {jugador.equipoActual && (
            <div>
              <p className="text-text-faint">Equipo actual</p>
              <p className="text-text font-medium">{jugador.equipoActual}</p>
            </div>
          )}
          <div>
            <p className="text-text-faint">Rol</p>
            <p className="text-text font-medium">{jugador.rol}</p>
          </div>
        </div>
      </div>

      {hasStats && (
        <div className="mt-4">
          <h2 className="text-lg font-semibold text-text mb-3">Estadísticas</h2>
          <div className="grid grid-cols-3 gap-4">
            {jugador.kda !== undefined && (
              <div className="rounded-xl border border-border bg-bg-card p-4 text-center">
                <p className="text-2xl font-bold text-accent">{jugador.kda.toFixed(2)}</p>
                <p className="text-xs text-text-muted mt-1">KDA Promedio</p>
              </div>
            )}
            {jugador.torneosParticipados !== undefined && (
              <div className="rounded-xl border border-border bg-bg-card p-4 text-center">
                <p className="text-2xl font-bold text-accent">{jugador.torneosParticipados}</p>
                <p className="text-xs text-text-muted mt-1">Torneos</p>
              </div>
            )}
            {jugador.partidasJugadas !== undefined && (
              <div className="rounded-xl border border-border bg-bg-card p-4 text-center">
                <p className="text-2xl font-bold text-accent">{jugador.partidasJugadas}</p>
                <p className="text-xs text-text-muted mt-1">Partidas</p>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
