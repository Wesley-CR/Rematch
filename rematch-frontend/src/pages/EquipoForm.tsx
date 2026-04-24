import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { toast } from 'react-hot-toast'
import { useEquipo, useCreateEquipo, useUpdateEquipo, useVideojuegos } from '@/hooks/useEquipos'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'

export default function EquipoForm() {
  const { id } = useParams<{ id: string }>()
  const isEdit = !!id
  const equipoId = Number(id)
  const navigate = useNavigate()

  const { data: equipo, isLoading } = useEquipo(equipoId)
  const { data: videojuegos } = useVideojuegos()
  const createEquipo = useCreateEquipo()
  const updateEquipo = useUpdateEquipo(equipoId)

  const [form, setForm] = useState({ nombre: '', idJuego: 0 })
  const [formError, setFormError] = useState('')

  useEffect(() => {
    if (isEdit && equipo) {
      setForm({
        nombre: equipo.nombre ?? '',
        idJuego: equipo.idJuego ?? 0,
      })
    }
  }, [isEdit, equipo])

  useEffect(() => {
    if (!isEdit && videojuegos && videojuegos.length > 0 && form.idJuego === 0) {
      setForm((prev) => ({ ...prev, idJuego: videojuegos[0].idJuego }))
    }
  }, [videojuegos, isEdit, form.idJuego])

  if (isEdit && isLoading) return <LoadingSpinner className="py-24" />

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setFormError('')
    if (!form.nombre.trim()) { setFormError('El nombre es requerido.'); return }
    if (!form.idJuego) { setFormError('El videojuego es requerido.'); return }

    try {
      if (isEdit) {
        await updateEquipo.mutateAsync(form)
        toast.success('Equipo actualizado')
        navigate(`/equipos/${equipoId}`)
      } else {
        const created = await createEquipo.mutateAsync(form) as { id: number }
        toast.success('Equipo creado')
        navigate(`/equipos/${created.id}`)
      }
    } catch {
      toast.error('Error al guardar el equipo')
    }
  }

  const inputClass = 'w-full rounded-lg border border-border bg-bg-elevated px-3 py-2.5 text-sm text-text outline-none transition-all duration-200 focus:border-accent/60 focus:ring-1 focus:ring-accent/30'

  return (
    <div className="max-w-xl mx-auto">
      <h1 className="text-2xl font-bold text-text mb-6">
        {isEdit ? 'Editar equipo' : 'Nuevo equipo'}
      </h1>

      <form onSubmit={handleSubmit} className="space-y-5 rounded-xl border border-border bg-bg-card p-6">
        <div>
          <label className="mb-1.5 block text-sm font-medium text-text-muted">Nombre</label>
          <input
            type="text"
            value={form.nombre}
            onChange={(e) => setForm((p) => ({ ...p, nombre: e.target.value }))}
            className={inputClass}
          />
        </div>

        <div>
          <label className="mb-1.5 block text-sm font-medium text-text-muted">Videojuego</label>
          <select
            value={form.idJuego}
            onChange={(e) => setForm((p) => ({ ...p, idJuego: Number(e.target.value) }))}
            className={inputClass}
          >
            {videojuegos?.map((v) => (
              <option key={v.idJuego} value={v.idJuego}>{v.nombre}</option>
            ))}
          </select>
        </div>

        {formError && (
          <p className="rounded-lg border border-red-500/30 bg-red-500/10 px-3 py-2 text-sm text-red-400">
            {formError}
          </p>
        )}

        <div className="flex gap-3 pt-2">
          <button
            type="button"
            onClick={() => navigate(isEdit ? `/equipos/${equipoId}` : '/equipos')}
            className="flex-1 rounded-lg border border-border py-2.5 text-sm text-text-muted transition-all duration-200 hover:text-text"
          >
            Cancelar
          </button>
          <button
            type="submit"
            disabled={createEquipo.isPending || updateEquipo.isPending}
            className="flex-1 rounded-lg bg-accent py-2.5 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover disabled:opacity-60"
          >
            {isEdit ? 'Guardar cambios' : 'Crear equipo'}
          </button>
        </div>
      </form>
    </div>
  )
}
