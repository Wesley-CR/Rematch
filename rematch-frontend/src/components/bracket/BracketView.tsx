import { Play } from 'lucide-react'
import type { Partida, User } from '@/types'

interface BracketViewProps {
  partidas: Partida[]
  user?: User | null
  onRegistrar?: (partida: Partida) => void
}

interface MatchCardProps {
  partida: Partida
  canManage: boolean
  onRegistrar?: (partida: Partida) => void
}

function MatchCard({ partida, canManage, onRegistrar }: MatchCardProps) {
  const localWon = partida.ganador === partida.equipoLocal
  const visitanteWon = partida.ganador === partida.equipoVisitante
  const finalizada = partida.estado === 'FINALIZADA'
  const canRegister = canManage &&
    (partida.estado === 'PROGRAMADA' || partida.estado === 'EN_CURSO') &&
    !!partida.equipoLocal && !!partida.equipoVisitante &&
    !!partida.idEquipoLocal && !!partida.idEquipoVisitante

  return (
    <div className="w-52 rounded-lg border border-border bg-bg-card overflow-hidden">
      <div className={`flex items-center justify-between px-3 py-2 ${localWon ? 'text-accent font-semibold' : 'text-text'}`}>
        <span className="text-sm truncate">{partida.equipoLocal || 'TBD'}</span>
        {finalizada && <span className="ml-2 text-sm font-bold">{partida.marcadorLocal ?? '-'}</span>}
      </div>
      <div className="border-t border-border" />
      <div className={`flex items-center justify-between px-3 py-2 ${visitanteWon ? 'text-accent font-semibold' : 'text-text'}`}>
        <span className="text-sm truncate">{partida.equipoVisitante || 'TBD'}</span>
        {finalizada && <span className="ml-2 text-sm font-bold">{partida.marcadorVisitante ?? '-'}</span>}
      </div>
      <div className="border-t border-border px-3 py-1.5 flex items-center justify-between">
        {!finalizada && partida.fechaProgramada ? (
          <span className="text-xs text-text-muted">
            {new Date(partida.fechaProgramada).toLocaleDateString('es-AR', { day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' })}
          </span>
        ) : (
          <span />
        )}
        {canRegister && (
          <button
            onClick={() => onRegistrar?.(partida)}
            className="ml-auto flex items-center gap-1 rounded px-1.5 py-0.5 text-xs text-accent border border-accent/40 hover:bg-accent/10 transition-all duration-200"
          >
            <Play className="h-3 w-3" />
          </button>
        )}
      </div>
    </div>
  )
}

export function BracketView({ partidas, user, onRegistrar }: BracketViewProps) {
  if (!partidas || partidas.length === 0) {
    return <p className="text-center text-text-muted py-8">No hay partidas en el bracket.</p>
  }

  const canManage = user?.rol === 'ORGANIZADOR' || user?.rol === 'ARBITRO'

  const rondas = partidas.reduce<Record<number, Partida[]>>((acc, p) => {
    const r = p.ronda ?? 0
    if (!acc[r]) acc[r] = []
    acc[r].push(p)
    return acc
  }, {})

  const rondaNums = Object.keys(rondas).map(Number).sort((a, b) => a - b)

  const rondaLabels: Record<number, string> = {}
  const total = rondaNums.length
  rondaNums.forEach((r, i) => {
    if (i === total - 1) rondaLabels[r] = 'Final'
    else if (i === total - 2) rondaLabels[r] = 'Semifinal'
    else if (i === total - 3) rondaLabels[r] = 'Cuartos'
    else rondaLabels[r] = `Ronda ${r}`
  })

  return (
    <div className="overflow-x-auto pb-4">
      <div className="flex gap-8 items-start min-w-max">
        {rondaNums.map((ronda) => (
          <div key={ronda} className="flex flex-col gap-2">
            <h4 className="text-xs font-semibold uppercase tracking-wider text-text-muted mb-3 text-center">
              {rondaLabels[ronda]}
            </h4>
            <div className="flex flex-col gap-6 justify-around h-full">
              {rondas[ronda].map((partida) => (
                <MatchCard
                  key={partida.id}
                  partida={partida}
                  canManage={canManage}
                  onRegistrar={onRegistrar}
                />
              ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
