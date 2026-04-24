import { useState } from 'react'
import { X } from 'lucide-react'
import { toast } from 'react-hot-toast'
import { useEquipo } from '@/hooks/useEquipos'
import { useRegistrarResultado, getErrorMessage } from '@/hooks/useTorneos'
import type { Partida } from '@/types'

interface Props {
  partida: Partida
  torneoId: number
  onClose: () => void
  onSuccess: () => void
}

function generarStatsRandom(jugadores: Array<{ id: number }>) {
  return jugadores.map((j) => ({
    idJugador: j.id,
    kills: Math.floor(Math.random() * 20),
    deaths: Math.floor(Math.random() * 10),
    assists: Math.floor(Math.random() * 15),
    danoInfligido: Math.floor(Math.random() * 30000) + 5000,
    danoRecibido: Math.floor(Math.random() * 20000) + 3000,
    tiempoJugadoSeg: Math.floor(Math.random() * 1200) + 1200,
  }))
}

export function ResultadoModal({ partida, torneoId, onClose, onSuccess }: Props) {
  const { data: equipoLocal, isLoading: loadingLocal } = useEquipo(partida.idEquipoLocal ?? 0)
  const { data: equipoVisitante, isLoading: loadingVisitante } = useEquipo(partida.idEquipoVisitante ?? 0)
  const registrar = useRegistrarResultado(torneoId)

  const [ganadorId, setGanadorId] = useState<number | null>(null)
  const [marcadorLocal, setMarcadorLocal] = useState(0)
  const [marcadorVisitante, setMarcadorVisitante] = useState(0)

  const isLoading = loadingLocal || loadingVisitante
  const noJugadoresLocal = !isLoading && equipoLocal && (!equipoLocal.jugadores || equipoLocal.jugadores.length === 0)
  const noJugadoresVisitante = !isLoading && equipoVisitante && (!equipoVisitante.jugadores || equipoVisitante.jugadores.length === 0)
  const noJugadores = noJugadoresLocal || noJugadoresVisitante

  const handleConfirmar = async () => {
    if (!ganadorId) { toast.error('Seleccioná un ganador'); return }
    if (!equipoLocal?.jugadores || !equipoVisitante?.jugadores) return

    const estadisticas = [
      ...generarStatsRandom(equipoLocal.jugadores),
      ...generarStatsRandom(equipoVisitante.jugadores),
    ]

    try {
      await registrar.mutateAsync({
        idPartida: partida.id,
        idGanador: ganadorId,
        marcadorLocal,
        marcadorVisitante,
        estadisticas,
      })
      toast.success('Resultado registrado')
      onSuccess()
      onClose()
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm">
      <div className="w-full max-w-md rounded-xl border border-border bg-bg-elevated p-6 shadow-xl">
        <div className="flex items-center justify-between mb-5">
          <h3 className="text-lg font-semibold text-text">Registrar resultado</h3>
          <button onClick={onClose} className="text-text-muted hover:text-text transition-colors">
            <X className="h-5 w-5" />
          </button>
        </div>

        {isLoading ? (
          <div className="py-8 text-center text-text-muted text-sm">Cargando rosters...</div>
        ) : noJugadores ? (
          <div className="rounded-lg border border-yellow-500/30 bg-yellow-500/10 p-4 text-sm text-yellow-400">
            Este equipo no tiene jugadores registrados. Agregá jugadores al equipo antes de registrar resultados.
          </div>
        ) : (
          <>
            <p className="text-xs font-medium text-text-muted uppercase tracking-wider mb-3">Ganador</p>
            <div className="grid grid-cols-2 gap-3 mb-5">
              {[
                { id: partida.idEquipoLocal!, nombre: partida.equipoLocal },
                { id: partida.idEquipoVisitante!, nombre: partida.equipoVisitante },
              ].map((eq) => (
                <button
                  key={eq.id}
                  onClick={() => setGanadorId(eq.id)}
                  className={`rounded-lg border px-3 py-3 text-sm font-medium transition-all duration-200 ${
                    ganadorId === eq.id
                      ? 'border-accent bg-accent/10 text-accent'
                      : 'border-border text-text-muted hover:border-accent/40 hover:text-text'
                  }`}
                >
                  {eq.nombre}
                </button>
              ))}
            </div>

            <p className="text-xs font-medium text-text-muted uppercase tracking-wider mb-3">Marcador</p>
            <div className="grid grid-cols-2 gap-3 mb-6">
              <div>
                <label className="mb-1.5 block text-xs text-text-muted">{partida.equipoLocal}</label>
                <input
                  type="number"
                  min={0}
                  value={marcadorLocal}
                  onChange={(e) => setMarcadorLocal(Number(e.target.value))}
                  className="w-full rounded-lg border border-border bg-bg px-3 py-2 text-sm text-text outline-none focus:border-accent/60"
                />
              </div>
              <div>
                <label className="mb-1.5 block text-xs text-text-muted">{partida.equipoVisitante}</label>
                <input
                  type="number"
                  min={0}
                  value={marcadorVisitante}
                  onChange={(e) => setMarcadorVisitante(Number(e.target.value))}
                  className="w-full rounded-lg border border-border bg-bg px-3 py-2 text-sm text-text outline-none focus:border-accent/60"
                />
              </div>
            </div>

            <div className="flex gap-3">
              <button
                onClick={onClose}
                className="flex-1 rounded-lg border border-border py-2.5 text-sm text-text-muted transition-all duration-200 hover:text-text"
              >
                Cancelar
              </button>
              <button
                onClick={handleConfirmar}
                disabled={registrar.isPending || !ganadorId}
                className="flex-1 rounded-lg bg-accent py-2.5 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover disabled:opacity-60"
              >
                {registrar.isPending ? 'Enviando...' : 'Confirmar resultado'}
              </button>
            </div>
          </>
        )}
      </div>
    </div>
  )
}
