import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { toast } from 'react-hot-toast'
import { useTorneo, useCreateTorneo, useUpdateTorneo, getErrorMessage } from '@/hooks/useTorneos'
import { useQueryClient } from '@tanstack/react-query'
import { useVideojuegos } from '@/hooks/useEquipos'
import { useAuth } from '@/context/AuthContext'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import type { TorneoFormato, TorneoEstado } from '@/types'

const FORMATOS: { value: TorneoFormato; label: string }[] = [
  { value: 'SOLO_ELIM', label: 'Eliminación directa' },
  { value: 'GRUPOS_ELIM', label: 'Grupos + Playoffs' },
  { value: 'DOBLE_ELIM', label: 'Doble eliminación' },
]
const ESTADOS: { value: TorneoEstado; label: string }[] = [
  { value: 'BORRADOR', label: 'Borrador' },
  { value: 'INSCRIPCIONES_ABIERTAS', label: 'Inscripciones abiertas' },
  { value: 'LISTO_PARA_INICIAR', label: 'Listo para iniciar' },
  { value: 'EN_CURSO', label: 'En curso' },
  { value: 'FINALIZADO', label: 'Finalizado' },
  { value: 'PREMIOS_DISTRIBUIDOS', label: 'Premios distribuidos' },
]

export default function TorneoForm() {
  const { id } = useParams<{ id: string }>()
  const isEdit = !!id
  const torneoId = Number(id)
  const navigate = useNavigate()
  const { user } = useAuth()
  const isArbitro = user?.rol === 'ARBITRO'

  const { data: torneo, isLoading } = useTorneo(torneoId)
  const { data: videojuegos = [] } = useVideojuegos()
  const createTorneo = useCreateTorneo()
  const updateTorneo = useUpdateTorneo(torneoId)
  const { invalidateQueries } = useQueryClient()

  const [form, setForm] = useState({
    nombre: '',
    idJuego: 0,
    formato: 'SOLO_ELIM' as TorneoFormato,
    estado: 'BORRADOR' as TorneoEstado,
    fechaInicio: '',
    fechaFin: '',
    maxEquipos: 8,
    prizePoolTotal: 0,
  })
  const [formError, setFormError] = useState('')

  // Set default videojuego once loaded
  useEffect(() => {
    if (!isEdit && videojuegos.length > 0 && form.idJuego === 0) {
      setForm((prev) => ({ ...prev, idJuego: videojuegos[0].idJuego }))
    }
  }, [videojuegos, isEdit, form.idJuego])

  // Populate form in edit mode
  useEffect(() => {
    if (isEdit && torneo) {
      setForm({
        nombre: torneo.nombre ?? '',
        idJuego: torneo.idJuego ?? videojuegos[0]?.idJuego ?? 0,
        formato: torneo.formato ?? 'SOLO_ELIM',
        estado: torneo.estado ?? 'BORRADOR',
        fechaInicio: torneo.fechaInicio?.slice(0, 10) ?? '',
        fechaFin: torneo.fechaFin?.slice(0, 10) ?? '',
        maxEquipos: torneo.maxEquipos ?? 8,
        prizePoolTotal: torneo.prizePoolTotal ?? 0,
      })
    }
  }, [isEdit, torneo, videojuegos])

  if (isEdit && isLoading) return <LoadingSpinner className="py-24" />

  const set = (k: keyof typeof form, v: unknown) =>
    setForm((prev) => ({ ...prev, [k]: v }))

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setFormError('')

    if (!form.nombre.trim()) { setFormError('El nombre es requerido.'); return }
    if (!form.idJuego) { setFormError('El videojuego es requerido.'); return }
    if (!form.fechaInicio || !form.fechaFin) { setFormError('Las fechas son requeridas.'); return }
    if (form.fechaInicio > form.fechaFin) { setFormError('La fecha de inicio debe ser anterior a la de fin.'); return }

    try {
      if (isEdit) {
        await updateTorneo.mutateAsync(form)
        invalidateQueries({ queryKey: ['torneos'] })
        toast.success('Torneo actualizado')
        navigate(`/torneos/${torneoId}`)
      } else {
        const created = await createTorneo.mutateAsync(form) as { id: number }
        invalidateQueries({ queryKey: ['torneos'] })
        toast.success('Torneo creado')
        navigate(`/torneos/${created.id}`)
      }
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  const inputClass = (disabled?: boolean) =>
    `w-full rounded-lg border ${disabled ? 'border-border/50 bg-bg-elevated/50 text-text-faint cursor-not-allowed' : 'border-border bg-bg-elevated text-text focus:border-accent/60 focus:ring-1 focus:ring-accent/30'} px-3 py-2.5 text-sm outline-none transition-all duration-200`

  return (
    <div className="max-w-xl mx-auto">
      <h1 className="text-2xl font-bold text-text mb-6">
        {isEdit ? 'Editar torneo' : 'Nuevo torneo'}
      </h1>

      <form onSubmit={handleSubmit} className="space-y-5 rounded-xl border border-border bg-bg-card p-6">
        <div>
          <label className="mb-1.5 block text-sm font-medium text-text-muted">Nombre</label>
          <input
            type="text"
            value={form.nombre}
            onChange={(e) => set('nombre', e.target.value)}
            disabled={isArbitro}
            className={inputClass(isArbitro)}
          />
        </div>

        <div>
          <label className="mb-1.5 block text-sm font-medium text-text-muted">Videojuego</label>
          <select
            value={form.idJuego}
            onChange={(e) => set('idJuego', Number(e.target.value))}
            disabled={isArbitro}
            className={inputClass(isArbitro)}
          >
            {videojuegos.map((v) => (
              <option key={v.idJuego} value={v.idJuego}>{v.nombre}</option>
            ))}
          </select>
        </div>

        <div>
          <label className="mb-1.5 block text-sm font-medium text-text-muted">Formato</label>
          <select
            value={form.formato}
            onChange={(e) => set('formato', e.target.value as TorneoFormato)}
            className={inputClass()}
          >
            {FORMATOS.map((f) => <option key={f.value} value={f.value}>{f.label}</option>)}
          </select>
        </div>

        {isEdit && !isArbitro && (
          <div>
            <label className="mb-1.5 block text-sm font-medium text-text-muted">Estado</label>
            <select
              value={form.estado}
              onChange={(e) => set('estado', e.target.value as TorneoEstado)}
              className={inputClass()}
            >
              {ESTADOS.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
            </select>
          </div>
        )}

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="mb-1.5 block text-sm font-medium text-text-muted">Fecha inicio</label>
            <input
              type="date"
              value={form.fechaInicio}
              onChange={(e) => set('fechaInicio', e.target.value)}
              className={inputClass()}
            />
          </div>
          <div>
            <label className="mb-1.5 block text-sm font-medium text-text-muted">Fecha fin</label>
            <input
              type="date"
              value={form.fechaFin}
              onChange={(e) => set('fechaFin', e.target.value)}
              className={inputClass()}
            />
          </div>
        </div>

        <div>
          <label className="mb-1.5 block text-sm font-medium text-text-muted">Máx. equipos</label>
          <input
            type="number"
            min={2}
            value={form.maxEquipos}
            onChange={(e) => set('maxEquipos', Number(e.target.value))}
            className={inputClass()}
          />
        </div>

        <div>
          <label className="mb-1.5 block text-sm font-medium text-text-muted">Prize pool (USD)</label>
          <input
            type="number"
            min={0}
            value={form.prizePoolTotal}
            onChange={(e) => set('prizePoolTotal', Number(e.target.value))}
            disabled={isArbitro}
            className={inputClass(isArbitro)}
          />
        </div>

        {formError && (
          <p className="rounded-lg border border-red-500/30 bg-red-500/10 px-3 py-2 text-sm text-red-400">
            {formError}
          </p>
        )}

        <div className="flex gap-3 pt-2">
          <button
            type="button"
            onClick={() => navigate(isEdit ? `/torneos/${torneoId}` : '/torneos')}
            className="flex-1 rounded-lg border border-border py-2.5 text-sm text-text-muted transition-all duration-200 hover:text-text"
          >
            Cancelar
          </button>
          <button
            type="submit"
            disabled={createTorneo.isPending || updateTorneo.isPending}
            className="flex-1 rounded-lg bg-accent py-2.5 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover disabled:opacity-60"
          >
            {isEdit ? 'Guardar cambios' : 'Crear torneo'}
          </button>
        </div>
      </form>
    </div>
  )
}
