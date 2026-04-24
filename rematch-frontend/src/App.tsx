import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { Toaster } from 'react-hot-toast'
import { AuthProvider } from '@/context/AuthContext'
import { ProtectedRoute } from '@/components/ProtectedRoute'
import { Layout } from '@/components/layout/Layout'
import Login from '@/pages/Login'
import Torneos from '@/pages/Torneos'
import TorneoDetalle from '@/pages/TorneoDetalle'
import TorneoForm from '@/pages/TorneoForm'
import Equipos from '@/pages/Equipos'
import EquipoDetalle from '@/pages/EquipoDetalle'
import EquipoForm from '@/pages/EquipoForm'
import JugadorDetalle from '@/pages/JugadorDetalle'
import PartidaDetalle from '@/pages/PartidaDetalle'
import NotAuthorized from '@/pages/NotAuthorized'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: { retry: 1, refetchOnWindowFocus: false },
  },
})

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <AuthProvider>
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route element={<Layout />}>
              <Route path="/" element={<Navigate to="/torneos" replace />} />
              <Route path="/torneos" element={<Torneos />} />
              <Route
                path="/torneos/nuevo"
                element={
                  <ProtectedRoute roles={['ORGANIZADOR']}>
                    <TorneoForm />
                  </ProtectedRoute>
                }
              />
              <Route path="/torneos/:id" element={<TorneoDetalle />} />
              <Route
                path="/torneos/:id/editar"
                element={
                  <ProtectedRoute roles={['ORGANIZADOR', 'ARBITRO']}>
                    <TorneoForm />
                  </ProtectedRoute>
                }
              />
              <Route path="/equipos" element={<Equipos />} />
              <Route
                path="/equipos/nuevo"
                element={
                  <ProtectedRoute roles={['ORGANIZADOR']}>
                    <EquipoForm />
                  </ProtectedRoute>
                }
              />
              <Route path="/equipos/:id" element={<EquipoDetalle />} />
              <Route
                path="/equipos/:id/editar"
                element={
                  <ProtectedRoute roles={['ORGANIZADOR']}>
                    <EquipoForm />
                  </ProtectedRoute>
                }
              />
              <Route path="/jugadores/:id" element={<JugadorDetalle />} />
              <Route path="/partidas/:id" element={<PartidaDetalle />} />
              <Route path="/no-autorizado" element={<NotAuthorized />} />
            </Route>
          </Routes>
          <Toaster
            position="top-right"
            toastOptions={{
              style: {
                background: '#1a1a26',
                color: '#e8e8f0',
                border: '1px solid #2a2a3d',
              },
            }}
          />
        </AuthProvider>
      </BrowserRouter>
    </QueryClientProvider>
  )
}
