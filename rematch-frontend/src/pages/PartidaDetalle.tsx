import { useParams, useSearchParams, Link } from 'react-router-dom'
import { ChevronLeft } from 'lucide-react'
import { usePartida } from '@/hooks/useTorneos'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { StatusBadge } from '@/components/ui/StatusBadge'
import type { EstadisticaJugador } from '@/types'

function ratingColor(r?: number) {
  if (r === undefined || r === null) return 'text-text-muted'
  if (r > 7) return 'text-green-400'
  if (r >= 4) return 'text-yellow-400'
  return 'text-red-400'
}

function StatsTable({ titulo, stats }: { titulo: string; stats: EstadisticaJugador[] }) {
  const sorted = [...stats].sort((a, b) => (b.ratingCalculado ?? 0) - (a.ratingCalculado ?? 0))
  return (
    <div className="rounded-xl border border-border bg-bg-card overflow-hidden">
      <div className="px-5 py-3 border-b border-border">
        <h3 className="font-semibold text-text text-sm">{titulo}</h3>
      </div>
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-border text-left text-xs text-text-faint uppercase tracking-wider">
            <th className="px-4 py-2">Jugador</th>
            <th className="px-4 py-2 text-center">K</th>
            <th className="px-4 py-2 text-center">D</th>
            <th className="px-4 py-2 text-center">A</th>
            <th className="px-4 py-2 text-right">Daño</th>
            <th className="px-4 py-2 text-right">Rating</th>
          </tr>
        </thead>
        <tbody>
          {sorted.map((s) => (
            <tr key={s.idJugador} className="border-b border-border last:border-0 hover:bg-bg-elevated/50">
              <td className="px-4 py-2 text-text font-medium">{s.nickname}</td>
              <td className="px-4 py-2 text-center text-text-muted">{s.kills ?? '-'}</td>
              <td className="px-4 py-2 text-center text-text-muted">{s.deaths ?? '-'}</td>
              <td className="px-4 py-2 text-center text-text-muted">{s.assists ?? '-'}</td>
              <td className="px-4 py-2 text-right text-text-muted">{s.danoInfligido?.toLocaleString() ?? '-'}</td>
              <td className={`px-4 py-2 text-right font-semibold ${ratingColor(s.ratingCalculado)}`}>
                {s.ratingCalculado != null ? Number(s.ratingCalculado).toFixed(1) : '-'}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default function PartidaDetalle() {
  const { id } = useParams<{ id: string }>()
  const [searchParams] = useSearchParams()
  const idTorneo = searchParams.get('torneo')

  const { data: partida, isLoading, error } = usePartida(Number(id))

  if (isLoading) return <LoadingSpinner className="py-24" />
  if (error || !partida) return (
    <div className="rounded-lg border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-400">
      Partida no encontrada.
    </div>
  )

  const backHref = idTorneo ? `/torneos/${idTorneo}` : '/torneos'
  const backLabel = partida.nombreTorneo ?? 'Torneos'

  const statsLocal = partida.estadisticas?.filter((s) => s.idEquipo === partida.idEquipoLocal) ?? []
  const statsVisitante = partida.estadisticas?.filter((s) => s.idEquipo === partida.idEquipoVisitante) ?? []
  const hasStats = partida.estadisticas && partida.estadisticas.length > 0

  const rondaLabel = (() => {
    switch (partida.ronda) {
      case 1: return 'Ronda 1'
      default: return `Ronda ${partida.ronda}`
    }
  })()

  return (
    <div className="max-w-4xl mx-auto">
      <div className="mb-6 flex items-center gap-3">
        <Link to={backHref} className="flex items-center gap-1 text-sm text-text-muted hover:text-accent transition-colors">
          <ChevronLeft className="h-4 w-4" />
          {backLabel}
        </Link>
        <span className="text-text-faint">/</span>
        <span className="text-sm text-text-muted">{rondaLabel}</span>
        <StatusBadge estado={partida.estado} />
      </div>

      {/* Scoreboard */}
      <div className="rounded-xl border border-border bg-bg-card p-8 mb-6 text-center">
        <div className="flex items-center justify-center gap-8">
          <div className={`flex-1 text-right ${partida.ganador === partida.equipoLocal ? 'text-accent' : 'text-text'}`}>
            <p className="text-xl font-bold">{partida.equipoLocal || 'TBD'}</p>
            {partida.ganador === partida.equipoLocal && (
              <p className="text-xs text-accent mt-1 font-semibold uppercase tracking-wider">Ganador</p>
            )}
          </div>

          <div className="flex items-center gap-4 shrink-0">
            <span className="text-5xl font-black text-text">
              {partida.estado === 'FINALIZADA' ? partida.marcadorLocal ?? 0 : '—'}
            </span>
            <span className="text-2xl text-text-faint">—</span>
            <span className="text-5xl font-black text-text">
              {partida.estado === 'FINALIZADA' ? partida.marcadorVisitante ?? 0 : '—'}
            </span>
          </div>

          <div className={`flex-1 text-left ${partida.ganador === partida.equipoVisitante ? 'text-accent' : 'text-text'}`}>
            <p className="text-xl font-bold">{partida.equipoVisitante || 'TBD'}</p>
            {partida.ganador === partida.equipoVisitante && (
              <p className="text-xs text-accent mt-1 font-semibold uppercase tracking-wider">Ganador</p>
            )}
          </div>
        </div>
      </div>

      {/* Stats */}
      {partida.estado !== 'FINALIZADA' ? (
        <div className="rounded-lg border border-border bg-bg-card p-6 text-center text-text-muted text-sm">
          Esta partida aún no se ha jugado.
        </div>
      ) : !hasStats ? (
        <div className="rounded-lg border border-border bg-bg-card p-6 text-center text-text-muted text-sm">
          No hay estadísticas registradas para esta partida.
        </div>
      ) : (
        <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
          {statsLocal.length > 0 && (
            <StatsTable titulo={partida.equipoLocal} stats={statsLocal} />
          )}
          {statsVisitante.length > 0 && (
            <StatsTable titulo={partida.equipoVisitante} stats={statsVisitante} />
          )}
        </div>
      )}
    </div>
  )
}
