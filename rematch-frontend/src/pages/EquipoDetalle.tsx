import { useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { Edit2, Trash2, Wand2 } from 'lucide-react'
import { toast } from 'react-hot-toast'
import { useEquipo, useDeleteEquipo, useCreateJugador } from '@/hooks/useEquipos'
import { useAuth } from '@/context/AuthContext'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { EmptyState } from '@/components/ui/EmptyState'
import { ConfirmDialog } from '@/components/ui/ConfirmDialog'

const PREFIXES = ['Dark', 'Ghost', 'Nova', 'Blaze', 'Storm', 'Ice', 'Cyber', 'Neon', 'Void', 'Hyper']
const SUFFIXES = ['Wolf', 'Fox', 'Hawk', 'Blade', 'Zero', 'Rex', 'Byte', 'Flux', 'Viper', 'Ace']
const PAISES = ['AR', 'BR', 'MX', 'CL', 'CO', 'PE', 'US', 'ES', 'DE', 'KR']
const ROLES_JUGADOR = ['CAPITAN', 'JUGADOR', 'JUGADOR', 'JUGADOR', 'SUPLENTE']

function randomNick(used: Set<string>): string {
  let nick: string
  do {
    nick = PREFIXES[Math.floor(Math.random() * PREFIXES.length)] +
           SUFFIXES[Math.floor(Math.random() * SUFFIXES.length)] +
           Math.floor(Math.random() * 99)
  } while (used.has(nick))
  used.add(nick)
  return nick
}

export default function EquipoDetalle() {
  const { id } = useParams<{ id: string }>()
  const equipoId = Number(id)
  const navigate = useNavigate()
  const { user } = useAuth()
  const { data: equipo, isLoading, error } = useEquipo(equipoId)
  const deleteEquipo = useDeleteEquipo()
  const createJugador = useCreateJugador(equipoId)
  const [deleteOpen, setDeleteOpen] = useState(false)
  const [generating, setGenerating] = useState(false)

  if (isLoading) return <LoadingSpinner className="py-24" />
  if (error || !equipo) return (
    <div className="rounded-lg border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-400">
      Equipo no encontrado.
    </div>
  )

  const isOrg = user?.rol === 'ORGANIZADOR'

  const handleGenerarJugadores = async () => {
    setGenerating(true)
    const used = new Set<string>()
    try {
      for (let i = 0; i < 5; i++) {
        await createJugador.mutateAsync({
          nickname: randomNick(used),
          idEquipo: equipoId,
          rol: ROLES_JUGADOR[i],
          pais: PAISES[Math.floor(Math.random() * PAISES.length)],
        } as never)
      }
      toast.success('5 jugadores generados')
    } catch {
      toast.error('Error al generar jugadores')
    } finally {
      setGenerating(false)
    }
  }

  const handleDelete = async () => {
    try {
      await deleteEquipo.mutateAsync(equipoId)
      toast.success('Equipo eliminado')
      navigate('/equipos')
    } catch {
      toast.error('Error al eliminar el equipo')
    }
  }

  return (
    <div>
      <div className="mb-6 flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-text mb-1">{equipo.nombre}</h1>
          <div className="flex gap-4 text-sm text-text-muted">
            <span>{equipo.videojuego}</span>
            {equipo.organizacion && <span>{equipo.organizacion}</span>}
            <span className={`rounded-full px-2 py-0.5 text-xs border ${
              equipo.estado === 'ACTIVO'
                ? 'bg-green-500/10 text-green-400 border-green-500/30'
                : 'bg-red-500/10 text-red-400 border-red-500/30'
            }`}>{equipo.estado}</span>
          </div>
        </div>

        {isOrg && (
          <div className="flex gap-2">
            <button
              onClick={handleGenerarJugadores}
              disabled={generating}
              className="flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-sm text-text-muted transition-all duration-200 hover:border-accent/40 hover:text-accent disabled:opacity-60"
            >
              <Wand2 className="h-3.5 w-3.5" />
              {generating ? 'Generando...' : 'Generar jugadores'}
            </button>
            <Link
              to={`/equipos/${equipoId}/editar`}
              className="flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-sm text-text-muted transition-all duration-200 hover:border-accent/40 hover:text-accent"
            >
              <Edit2 className="h-3.5 w-3.5" />
              Editar
            </Link>
            <button
              onClick={() => setDeleteOpen(true)}
              className="flex items-center gap-1.5 rounded-lg border border-red-500/40 px-3 py-1.5 text-sm text-red-400 transition-all duration-200 hover:bg-red-500/10"
            >
              <Trash2 className="h-3.5 w-3.5" />
              Eliminar
            </button>
          </div>
        )}
      </div>

      <div className="rounded-xl border border-border bg-bg-card overflow-hidden">
        <div className="px-5 py-4 border-b border-border">
          <h2 className="font-semibold text-text">Roster</h2>
        </div>

        {!equipo.jugadores || equipo.jugadores.length === 0 ? (
          <EmptyState title="Sin jugadores" className="py-8" />
        ) : (
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-border text-left text-text-faint text-xs uppercase tracking-wider">
                <th className="px-5 py-3">Nickname</th>
                <th className="px-5 py-3">Rol</th>
                <th className="px-5 py-3">País</th>
                <th className="px-5 py-3">Estado</th>
              </tr>
            </thead>
            <tbody>
              {equipo.jugadores.map((jugador) => (
                <tr key={jugador.id} className="border-b border-border last:border-0 hover:bg-bg-elevated/50">
                  <td className="px-5 py-3">
                    <Link
                      to={`/jugadores/${jugador.id}`}
                      className="text-accent hover:text-accent-hover font-medium transition-colors"
                    >
                      {jugador.nickname}
                    </Link>
                  </td>
                  <td className="px-5 py-3 text-text-muted">{jugador.rol}</td>
                  <td className="px-5 py-3 text-text-muted">{jugador.pais}</td>
                  <td className="px-5 py-3">
                    <span className={`rounded-full px-2 py-0.5 text-xs border ${
                      jugador.estado === 'ACTIVO'
                        ? 'bg-green-500/10 text-green-400 border-green-500/30'
                        : jugador.estado === 'SUSPENDIDO'
                        ? 'bg-red-500/10 text-red-400 border-red-500/30'
                        : 'bg-text-faint/20 text-text-muted border-text-faint/30'
                    }`}>
                      {jugador.estado}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <ConfirmDialog
        open={deleteOpen}
        onOpenChange={setDeleteOpen}
        title="Eliminar equipo"
        description={`¿Eliminás el equipo "${equipo.nombre}"? Esta acción no se puede deshacer.`}
        confirmLabel="Eliminar"
        onConfirm={handleDelete}
        destructive
      />
    </div>
  )
}
