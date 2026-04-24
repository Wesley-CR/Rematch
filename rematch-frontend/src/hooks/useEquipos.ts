import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import client from '@/api/client'
import type { Equipo, Jugador } from '@/types'

export interface Videojuego { idJuego: number; nombre: string }

export function useVideojuegos() {
  return useQuery<Videojuego[]>({
    queryKey: ['videojuegos'],
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    queryFn: () => client.get<any[]>('/api/videojuegos').then((r) => r.data),
  })
}

// eslint-disable-next-line @typescript-eslint/no-explicit-any
const normJugador = (j: any): Jugador => ({ ...j, id: j.idJugador ?? j.id })
// eslint-disable-next-line @typescript-eslint/no-explicit-any
const normEquipo = (e: any): Equipo => ({
  ...e,
  id: e.idEquipo ?? e.id,
  jugadores: e.jugadores?.map(normJugador),
})

export function useEquipos() {
  return useQuery<Equipo[]>({
    queryKey: ['equipos'],
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    queryFn: () => client.get<any[]>('/api/equipos').then((r) => r.data.map(normEquipo)),
  })
}

export function useEquipo(id: number) {
  return useQuery<Equipo>({
    queryKey: ['equipos', id],
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    queryFn: () => client.get<any>(`/api/equipos/${id}`).then((r) => normEquipo(r.data)),
    enabled: !!id,
  })
}

export function useCreateEquipo() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (data: Partial<Equipo>) =>
      // eslint-disable-next-line @typescript-eslint/no-explicit-any
      client.post<any>('/api/equipos', data).then((r) => normEquipo(r.data)),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['equipos'] }),
  })
}

export function useUpdateEquipo(id: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (data: Partial<Equipo>) =>
      client.put<Equipo>(`/api/equipos/${id}`, data).then((r) => r.data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['equipos'] })
      qc.invalidateQueries({ queryKey: ['equipos', id] })
    },
  })
}

export function useDeleteEquipo() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => client.delete(`/api/equipos/${id}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['equipos'] }),
  })
}

export function useJugador(id: number) {
  return useQuery<Jugador>({
    queryKey: ['jugadores', id],
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    queryFn: () => client.get<any>(`/api/jugadores/${id}`).then((r) => normJugador(r.data)),
    enabled: !!id,
  })
}

export function useCreateJugador(equipoId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (data: Partial<Jugador> & { idEquipo: number }) =>
      client.post<Jugador>('/api/jugadores', data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['equipos', equipoId] }),
  })
}
