import { Link } from 'react-router-dom'
import { ShieldOff } from 'lucide-react'

export default function NotAuthorized() {
  return (
    <div className="flex min-h-[60vh] flex-col items-center justify-center text-center">
      <ShieldOff className="mb-4 h-16 w-16 text-text-faint" />
      <h2 className="text-2xl font-bold text-text">No tenés permisos para ver esta página</h2>
      <p className="mt-2 text-text-muted">Tu rol no tiene acceso a este recurso.</p>
      <Link
        to="/torneos"
        className="mt-6 rounded-lg bg-accent px-4 py-2 text-sm font-bold text-black transition-all duration-200 hover:bg-accent-hover"
      >
        Volver a Torneos
      </Link>
    </div>
  )
}
