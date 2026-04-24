import { useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { Gamepad2, Calendar, Trophy, Edit2, Trash2, Zap, DollarSign, UserPlus } from 'lucide-react'
import { toast } from 'react-hot-toast'
import { useQueryClient } from '@tanstack/react-query'
import {
  useTorneo,
  useDeleteTorneo,
  useGenerarBracket,
  useDistribuirPremios,
  useInscribirEquipo,
  useDescalificarEquipo,
  useReconfirmarEquipo,
  getErrorMessage,
} from '@/hooks/useTorneos'
import { useEquipos } from '@/hooks/useEquipos'
import { useAuth } from '@/context/AuthContext'
import { StatusBadge } from '@/components/ui/StatusBadge'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { EmptyState } from '@/components/ui/EmptyState'
import { ConfirmDialog } from '@/components/ui/ConfirmDialog'
import { BracketView } from '@/components/bracket/BracketView'
import { ResultadoModal } from '@/components/bracket/ResultadoModal'
import type { InscripcionEquipo, Partida } from '@/types'

export default function TorneoDetalle() {
  const { id } = useParams<{ id: string }>()
  const torneoId = Number(id)
  const navigate = useNavigate()
  const { user } = useAuth()

  const { data: torneo, isLoading, error } = useTorneo(torneoId)
  const { data: equiposDisponibles } = useEquipos()
  const qc = useQueryClient()
  const deleteTorneo = useDeleteTorneo()
  const generarBracket = useGenerarBracket(torneoId)
  const distribuirPremios = useDistribuirPremios(torneoId)
  const inscribirEquipo = useInscribirEquipo(torneoId)
  const descalificar = useDescalificarEquipo(torneoId)
  const reconfirmar = useReconfirmarEquipo(torneoId)

  const [tab, setTab] = useState<'info' | 'bracket' | 'partidas'>('info')
  const [deleteOpen, setDeleteOpen] = useState(false)
  const [inscribirOpen, setInscribirOpen] = useState(false)
  const [selectedEquipoId, setSelectedEquipoId] = useState<number | ''>('')
  const [resultadoPartida, setResultadoPartida] = useState<Partida | null>(null)

  if (isLoading) return <LoadingSpinner className="py-24" />
  if (error || !torneo) return (
    <div className="rounded-lg border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-400">
      Torneo no encontrado.
    </div>
  )

  const isOrg = user?.rol === 'ORGANIZADOR'
  const isArbitro = user?.rol === 'ARBITRO'
  const canEdit = isOrg || isArbitro
  const canManage = isOrg || isArbitro

  const inscripciones: InscripcionEquipo[] = torneo.inscripciones ?? []

  const handleDelete = async () => {
    try {
      await deleteTorneo.mutateAsync(torneoId)
      qc.invalidateQueries({ queryKey: ['torneos'] })
      toast.success('Torneo eliminado')
      navigate('/torneos')
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  const handleGenerarBracket = async () => {
    try {
      await generarBracket.mutateAsync()
      toast.success('Bracket generado')
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  const handleDistribuirPremios = async () => {
    try {
      await distribuirPremios.mutateAsync()
      toast.success('Premios distribuidos')
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  const handleInscribir = async () => {
    if (!selectedEquipoId) return
    try {
      await inscribirEquipo.mutateAsync(Number(selectedEquipoId))
      toast.success('Equipo inscripto')
      setInscribirOpen(false)
      setSelectedEquipoId('')
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  const handleDescalificar = async (idInscripcion: number) => {
    try {
      await descalificar.mutateAsync(idInscripcion)
      toast.success('Equipo descalificado')
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  const handleReconfirmar = async (idInscripcion: number) => {
    try {
      await reconfirmar.mutateAsync(idInscripcion)
      toast.success('Equipo reconfirmado')
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  const bracketVisible = torneo.estado === 'EN_CURSO' || torneo.estado === 'FINALIZADO' || torneo.estado === 'PREMIOS_DISTRIBUIDOS'

  return (
    <div>
      {/* Header */}
      <div className="mb-6 flex flex-wrap items-start justify-between gap-4">
        <div>
          <div className="flex items-center gap-3 mb-2">
            <h1 className="text-2xl font-bold text-text">{torneo.nombre}</h1>
            <StatusBadge estado={torneo.estado} />
          </div>
          <div className="flex flex-wrap gap-4 text-sm text-text-muted">
            <span className="flex items-center gap-1.5"><Gamepad2 className="h-3.5 w-3.5" />{torneo.videojuego}</span>
            <span className="flex items-center gap-1.5">
              <Calendar className="h-3.5 w-3.5" />
              {new Date(torneo.fechaInicio).toLocaleDateString('es-AR')} — {new Date(torneo.fechaFin).toLocaleDateString('es-AR')}
            </span>
            {torneo.prizePoolTotal > 0 && (
              <span className="flex items-center gap-1.5 text-accent">
                <Trophy className="h-3.5 w-3.5" />${torneo.prizePoolTotal.toLocaleString()}
              </span>
            )}
          </div>
        </div>

        <div className="flex flex-wrap gap-2">
          {canEdit && (
            <Link
              to={`/torneos/${torneoId}/editar`}
              className="flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-sm text-text-muted transition-all duration-200 hover:border-accent/40 hover:text-accent"
            >
              <Edit2 className="h-3.5 w-3.5" />
              Editar
            </Link>
          )}
          {isOrg && (
            <>
              <button
                onClick={handleGenerarBracket}
                disabled={generarBracket.isPending}
                className="flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-sm text-text-muted transition-all duration-200 hover:border-accent/40 hover:text-accent disabled:opacity-60"
              >
                <Zap className="h-3.5 w-3.5" />
                Generar Bracket
              </button>
              <button
                onClick={handleDistribuirPremios}
                disabled={distribuirPremios.isPending}
                className="flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-sm text-text-muted transition-all duration-200 hover:border-accent/40 hover:text-accent disabled:opacity-60"
              >
                <DollarSign className="h-3.5 w-3.5" />
                Distribuir Premios
              </button>
              <button
                onClick={() => setDeleteOpen(true)}
                className="flex items-center gap-1.5 rounded-lg border border-red-500/40 px-3 py-1.5 text-sm text-red-400 transition-all duration-200 hover:bg-red-500/10"
              >
                <Trash2 className="h-3.5 w-3.5" />
                Eliminar
              </button>
            </>
          )}
        </div>
      </div>

      {/* Tabs */}
      <div className="mb-6 flex gap-1 rounded-lg border border-border bg-bg-card p-1 w-fit">
        {(['info', 'bracket', 'partidas'] as const).map((t) => (
          <button
            key={t}
            onClick={() => setTab(t)}
            className={`rounded-md px-4 py-1.5 text-sm font-medium transition-all duration-200 capitalize ${
              tab === t
                ? 'bg-bg-elevated text-accent shadow-sm'
                : 'text-text-muted hover:text-text'
            }`}
          >
            {t === 'info' ? 'Info & Equipos' : t === 'bracket' ? 'Bracket' : 'Partidas'}
          </button>
        ))}
      </div>

      {tab === 'info' && (
        <div>
          {/* Info card */}
          <div className="mb-6 rounded-xl border border-border bg-bg-card p-5 grid grid-cols-2 gap-4 sm:grid-cols-4 text-sm">
            <div>
              <p className="text-text-faint">Formato</p>
              <p className="text-text font-medium">{torneo.formato}</p>
            </div>
            <div>
              <p className="text-text-faint">Max equipos</p>
              <p className="text-text font-medium">{torneo.maxEquipos}</p>
            </div>
            <div>
              <p className="text-text-faint">Inscritos</p>
              <p className="text-text font-medium">{inscripciones.length}</p>
            </div>
            <div>
              <p className="text-text-faint">Prize pool</p>
              <p className="text-accent font-medium">${torneo.prizePoolTotal?.toLocaleString() ?? 0}</p>
            </div>
          </div>

          {/* Equipos */}
          <div className="rounded-xl border border-border bg-bg-card overflow-hidden">
            <div className="flex items-center justify-between px-5 py-4 border-b border-border">
              <h2 className="font-semibold text-text">Equipos inscritos</h2>
              {isOrg && (
                <button
                  onClick={() => setInscribirOpen(true)}
                  className="flex items-center gap-1.5 rounded-lg bg-accent px-3 py-1.5 text-xs font-bold text-black transition-all duration-200 hover:bg-accent-hover"
                >
                  <UserPlus className="h-3.5 w-3.5" />
                  Inscribir equipo
                </button>
              )}
            </div>

            {inscripciones.length === 0 ? (
              <EmptyState title="Sin equipos inscritos" className="py-8" />
            ) : (
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-border text-left text-text-faint text-xs uppercase tracking-wider">
                    <th className="px-5 py-3">Equipo</th>
                    <th className="px-5 py-3">Estado</th>
                    <th className="px-5 py-3">Inscripción</th>
                    {canManage && <th className="px-5 py-3 text-right">Acciones</th>}
                  </tr>
                </thead>
                <tbody>
                  {inscripciones.map((insc) => (
                    <tr key={insc.equipoId} className="border-b border-border last:border-0 hover:bg-bg-elevated/50">
                      <td className="px-5 py-3 text-text font-medium">{insc.equipoNombre}</td>
                      <td className="px-5 py-3">
                        <span className={`rounded-full px-2 py-0.5 text-xs border ${
                          insc.estado === 'ACTIVO'
                            ? 'bg-green-500/10 text-green-400 border-green-500/30'
                            : insc.estado === 'DESCALIFICADO'
                            ? 'bg-red-500/10 text-red-400 border-red-500/30'
                            : 'bg-text-faint/20 text-text-muted border-text-faint/30'
                        }`}>
                          {insc.estado}
                        </span>
                      </td>
                      <td className="px-5 py-3 text-text-muted">
                        {new Date(insc.fechaInscripcion).toLocaleDateString('es-AR')}
                      </td>
                      {canManage && (
                        <td className="px-5 py-3 text-right">
                          <div className="flex justify-end gap-2">
                            {insc.estado !== 'DESCALIFICADO' && (
                              <button
                                onClick={() => handleDescalificar(insc.idInscripcion)}
                                className="rounded px-2 py-1 text-xs border border-red-500/40 text-red-400 hover:bg-red-500/10 transition-all duration-200"
                              >
                                Descalificar
                              </button>
                            )}
                            {insc.estado === 'DESCALIFICADO' && (
                              <button
                                onClick={() => handleReconfirmar(insc.idInscripcion)}
                                className="rounded px-2 py-1 text-xs border border-accent/40 text-accent hover:bg-accent/10 transition-all duration-200"
                              >
                                Reconfirmar
                              </button>
                            )}
                          </div>
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
      )}

      {tab === 'bracket' && (
        bracketVisible && torneo.partidas ? (
          <BracketView
            partidas={torneo.partidas}
            user={user}
            onRegistrar={(p) => setResultadoPartida(p)}
          />
        ) : (
          <EmptyState
            title="Bracket no disponible"
            description="El bracket se generará cuando el torneo inicie."
            icon={<Zap className="h-12 w-12" />}
          />
        )
      )}

      {tab === 'partidas' && (() => {
        const partidas = [...(torneo.partidas ?? [])].sort((a, b) => a.ronda - b.ronda)
        const rondaNums = [...new Set(partidas.map((p) => p.ronda))].sort((a, b) => a - b)
        const total = rondaNums.length
        const rondaLabels: Record<number, string> = {}
        rondaNums.forEach((r, i) => {
          if (i === total - 1) rondaLabels[r] = 'Final'
          else if (i === total - 2) rondaLabels[r] = 'Semifinal'
          else if (i === total - 3) rondaLabels[r] = 'Cuartos'
          else rondaLabels[r] = `Ronda ${r}`
        })

        return partidas.length === 0 ? (
          <EmptyState title="Sin partidas" description="El bracket aún no fue generado." icon={<Zap className="h-12 w-12" />} />
        ) : (
          <div className="rounded-xl border border-border bg-bg-card overflow-hidden">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-border text-left text-xs text-text-faint uppercase tracking-wider">
                  <th className="px-5 py-3">Ronda</th>
                  <th className="px-5 py-3">Equipos</th>
                  <th className="px-5 py-3">Estado</th>
                  <th className="px-5 py-3">Marcador</th>
                  <th className="px-5 py-3 text-right">Acciones</th>
                </tr>
              </thead>
              <tbody>
                {partidas.map((p) => {
                  const finalizada = p.estado === 'FINALIZADA'
                  const puedeRegistrar = canManage &&
                    (p.estado === 'PROGRAMADA' || p.estado === 'EN_CURSO') &&
                    !!p.equipoLocal && !!p.equipoVisitante &&
                    !!p.idEquipoLocal && !!p.idEquipoVisitante
                  return (
                    <tr key={p.id} className="border-b border-border last:border-0 hover:bg-bg-elevated/50">
                      <td className="px-5 py-3 text-text-muted">{rondaLabels[p.ronda] ?? `Ronda ${p.ronda}`}</td>
                      <td className="px-5 py-3 text-text">
                        {p.equipoLocal || 'TBD'} <span className="text-text-faint">vs</span> {p.equipoVisitante || 'TBD'}
                      </td>
                      <td className="px-5 py-3">
                        <span className={`rounded-full px-2 py-0.5 text-xs border ${
                          p.estado === 'FINALIZADA'
                            ? 'bg-green-500/10 text-green-400 border-green-500/30'
                            : p.estado === 'EN_CURSO'
                            ? 'bg-accent/10 text-accent border-accent/30'
                            : 'bg-text-faint/20 text-text-muted border-text-faint/30'
                        }`}>{p.estado}</span>
                      </td>
                      <td className="px-5 py-3 text-text-muted">
                        {finalizada ? `${p.marcadorLocal ?? 0} — ${p.marcadorVisitante ?? 0}` : '—'}
                      </td>
                      <td className="px-5 py-3 text-right">
                        <div className="flex justify-end gap-2">
                          {finalizada && (
                            <Link
                              to={`/partidas/${p.id}?torneo=${torneoId}`}
                              className="rounded px-2 py-1 text-xs border border-accent/40 text-accent hover:bg-accent/10 transition-all duration-200"
                            >
                              Ver stats
                            </Link>
                          )}
                          {puedeRegistrar && (
                            <button
                              onClick={() => setResultadoPartida(p)}
                              className="rounded px-2 py-1 text-xs border border-border text-text-muted hover:border-accent/40 hover:text-accent transition-all duration-200"
                            >
                              Registrar
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )
      })()}

      {/* Modals */}
      <ConfirmDialog
        open={deleteOpen}
        onOpenChange={setDeleteOpen}
        title="Eliminar torneo"
        description={`¿Eliminás el torneo "${torneo.nombre}"? Esta acción no se puede deshacer.`}
        confirmLabel="Eliminar"
        onConfirm={handleDelete}
        destructive
      />

      {resultadoPartida && (
        <ResultadoModal
          partida={resultadoPartida}
          torneoId={torneoId}
          onClose={() => setResultadoPartida(null)}
          onSuccess={() => setResultadoPartida(null)}
        />
      )}

      {inscribirOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm">
          <div className="w-full max-w-sm rounded-xl border border-border bg-bg-elevated p-6 shadow-xl">
            <h3 className="text-lg font-semibold text-text mb-4">Inscribir equipo</h3>
            <select
              value={selectedEquipoId}
              onChange={(e) => setSelectedEquipoId(Number(e.target.value) || '')}
              className="w-full rounded-lg border border-border bg-bg px-3 py-2 text-sm text-text outline-none focus:border-accent/60"
            >
              <option value="">Seleccioná un equipo...</option>
              {equiposDisponibles?.map((eq) => (
                <option key={eq.id} value={eq.id}>{eq.nombre}</option>
              ))}
            </select>
            <div className="mt-4 flex justify-end gap-3">
              <button
                onClick={() => setInscribirOpen(false)}
                className="rounded-lg border border-border px-4 py-2 text-sm text-text-muted hover:text-text transition-all duration-200"
              >
                Cancelar
              </button>
              <button
                onClick={handleInscribir}
                disabled={!selectedEquipoId || inscribirEquipo.isPending}
                className="rounded-lg bg-accent px-4 py-2 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover disabled:opacity-60"
              >
                Inscribir
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
