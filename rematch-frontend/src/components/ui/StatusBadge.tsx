import type { TorneoEstado } from '@/types'

const config: Record<TorneoEstado, { label: string; className: string }> = {
  BORRADOR: { label: 'Borrador', className: 'bg-text-faint/20 text-text-muted border-text-faint/40' },
  INSCRIPCIONES_ABIERTAS: { label: 'Inscripciones', className: 'bg-accent/10 text-accent border-accent/40' },
  LISTO_PARA_INICIAR: { label: 'Listo', className: 'bg-yellow-500/10 text-yellow-400 border-yellow-500/40' },
  EN_CURSO: { label: 'En Curso', className: 'bg-green-500/10 text-green-400 border-green-500/40' },
  FINALIZADO: { label: 'Finalizado', className: 'bg-purple-500/10 text-purple-400 border-purple-500/40' },
  PREMIOS_DISTRIBUIDOS: { label: 'Premios Dist.', className: 'bg-yellow-600/10 text-yellow-500 border-yellow-600/40' },
}

export function StatusBadge({ estado }: { estado: TorneoEstado }) {
  const { label, className } = config[estado] ?? config.BORRADOR
  return (
    <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium ${className}`}>
      {label}
    </span>
  )
}
