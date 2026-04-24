import { useQuery, useInfiniteQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import client from '@/api/client'
import type { Torneo, InscripcionEquipo, Partida } from '@/types'

// eslint-disable-next-line @typescript-eslint/no-explicit-any
export const getErrorMessage = (err: any): string => {
  if (!err) return 'Error desconocido'
  if (typeof err !== 'object') return String(err)
  return String(err.message ?? err.response?.data?.error ?? 'Error desconocido')
}

// eslint-disable-next-line @typescript-eslint/no-explicit-any
const normInscripcion = (i: any): InscripcionEquipo => ({
  ...i,
  idInscripcion: i.idInscripcion,
  equipoId: i.equipoId ?? i.idEquipo ?? i.id,
  equipoNombre: i.equipoNombre ?? i.nombreEquipo,
})

// eslint-disable-next-line @typescript-eslint/no-explicit-any
export const normPartida = (p: any) => ({
  ...p,
  id: p.idPartida ?? p.id,
  equipoLocal: p.nombreEquipoLocal ?? p.equipoLocal,
  equipoVisitante: p.nombreEquipoVisitante ?? p.equipoVisitante,
  ganador: p.nombreEquipoGanador ?? p.ganador,
})

// eslint-disable-next-line @typescript-eslint/no-explicit-any
const normTorneo = (t: any): Torneo => {
  const rawInscripciones = Array.isArray(t.inscripciones) ? t.inscripciones : []
  return {
    ...t,
    id: t.idTorneo ?? t.id,
    videojuego: t.nombreJuego ?? t.videojuego,
    idJuego: t.idJuego,
    inscripciones: rawInscripciones.map(normInscripcion),
    equiposInscritos: typeof t.equiposInscritos === 'number' ? t.equiposInscritos : rawInscripciones.length,
    partidas: Array.isArray(t.partidas) ? t.partidas.map(normPartida) : undefined,
  }
}

export function useTorneos() {
  return useInfiniteQuery({
    queryKey: ['torneos'],
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    queryFn: ({ pageParam }) =>
      client.get<any>(`/api/torneos?page=${pageParam}&size=20`).then((r) => ({
        ...r.data,
        content: (r.data.content as any[]).map(normTorneo) as Torneo[],
      })),
    initialPageParam: 0,
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    getNextPageParam: (lastPage: any) => (lastPage.last ? undefined : lastPage.number + 1),
  })
}

export function useTorneo(id: number) {
  return useQuery<Torneo>({
    queryKey: ['torneos', id],
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    queryFn: () => client.get<any>(`/api/torneos/${id}`).then((r) => normTorneo(r.data)),
    enabled: !!id,
  })
}

export function useCreateTorneo() {
  return useMutation({
    mutationFn: (data: Partial<Torneo>) =>
      client.post<any>('/api/torneos', data).then((r) => normTorneo(r.data)),
  })
}

export function useUpdateTorneo(id: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (data: Partial<Torneo>) =>
      client.put<Torneo>(`/api/torneos/${id}`, data).then((r) => r.data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['torneos', id] })
    },
  })
}

export function useDeleteTorneo() {
  return useMutation({
    mutationFn: (id: number) => client.delete(`/api/torneos/${id}`),
    onSuccess: () => {},
  })
}

export function useGenerarBracket(id: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: () => client.post(`/api/torneos/${id}/bracket`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['torneos', id] }),
  })
}

export function useDistribuirPremios(id: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: () => client.post(`/api/torneos/${id}/distribuir-premios`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['torneos', id] }),
  })
}

export function useInscribirEquipo(torneoId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (equipoId: number) =>
      client.post(`/api/torneos/${torneoId}/inscripciones`, { idEquipo: equipoId }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['torneos', torneoId] }),
  })
}

export function useDescalificarEquipo(torneoId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (idInscripcion: number) =>
      client.patch(`/api/torneos/${torneoId}/inscripciones/${idInscripcion}/descalificar`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['torneos', torneoId] }),
  })
}

export function useReconfirmarEquipo(torneoId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (idInscripcion: number) =>
      client.patch(`/api/torneos/${torneoId}/inscripciones/${idInscripcion}/reconfirmar`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['torneos', torneoId] }),
  })
}

export function usePartida(id: number) {
  return useQuery<Partida>({
    queryKey: ['partidas', id],
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    queryFn: () => client.get<any>(`/api/partidas/${id}`).then((r) => normPartida(r.data)),
    enabled: !!id,
  })
}

export function useRegistrarResultado(torneoId: number) {
  const qc = useQueryClient()
  return useMutation({
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    mutationFn: ({ idPartida, ...data }: { idPartida: number;[key: string]: any }) =>
      client.post(`/api/partidas/${idPartida}/resultado`, data).then((r) => r.data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['torneos', torneoId] })
    },
  })
}
