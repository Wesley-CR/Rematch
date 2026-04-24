import type { Rol } from '@/types'

const config: Record<Rol, { label: string; className: string }> = {
  ORGANIZADOR: { label: 'Organizador', className: 'bg-accent/10 text-accent border-accent/40' },
  ARBITRO: { label: 'Árbitro', className: 'bg-purple-500/10 text-purple-400 border-purple-500/40' },
  ESPECTADOR: { label: 'Espectador', className: 'bg-text-faint/20 text-text-muted border-text-faint/40' },
}

export function RoleBadge({ rol }: { rol: Rol }) {
  const { label, className } = config[rol] ?? config.ESPECTADOR
  return (
    <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium ${className}`}>
      {label}
    </span>
  )
}
