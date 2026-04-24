export type Rol = 'ORGANIZADOR' | 'ARBITRO' | 'ESPECTADOR'

export interface User {
  idUsuario?: number
  username: string
  rol: Rol
}

export type TorneoEstado =
  | 'BORRADOR'
  | 'INSCRIPCIONES_ABIERTAS'
  | 'LISTO_PARA_INICIAR'
  | 'EN_CURSO'
  | 'FINALIZADO'
  | 'PREMIOS_DISTRIBUIDOS'

export type TorneoFormato = 'GRUPOS_ELIM' | 'SOLO_ELIM' | 'DOBLE_ELIM'

export interface Torneo {
  id: number
  nombre: string
  videojuego: string
  idJuego?: number
  formato: TorneoFormato
  estado: TorneoEstado
  fechaInicio: string
  fechaFin: string
  maxEquipos: number
  prizePoolTotal: number
  equiposInscritos?: number
  inscripciones?: InscripcionEquipo[]
  partidas?: Partida[]
}

export type EquipoEstado = 'ACTIVO' | 'INACTIVO' | 'DESCALIFICADO'

export interface Equipo {
  id: number
  idJuego?: number
  nombre: string
  videojuego: string
  organizacion: string
  estado: EquipoEstado
  fechaCreacion: string
  jugadores?: Jugador[]
}

export type JugadorEstado = 'ACTIVO' | 'INACTIVO' | 'SUSPENDIDO'
export type JugadorRol = 'CAPITAN' | 'JUGADOR' | 'SUPLENTE'

export interface Jugador {
  id: number
  nickname: string
  nombreReal: string
  pais: string
  rol: JugadorRol
  estado: JugadorEstado
  equipoActual?: string
  kda?: number
  torneosParticipados?: number
  partidasJugadas?: number
}

export type PartidaEstado = 'PROGRAMADA' | 'EN_CURSO' | 'FINALIZADA'

export interface EstadisticaJugador {
  idEstadistica: number
  idJugador: number
  nickname: string
  kills: number
  deaths: number
  assists: number
  danoInfligido?: number
  danoRecibido?: number
  tiempoJugadoSeg?: number
  ratingCalculado?: number
  idEquipo?: number
  nombreEquipo?: string
}

export interface Partida {
  id: number
  idEquipoLocal?: number
  idEquipoVisitante?: number
  idTorneo?: number
  nombreTorneo?: string
  ronda: number
  equipoLocal: string
  equipoVisitante: string
  estado: PartidaEstado
  marcadorLocal?: number
  marcadorVisitante?: number
  fechaProgramada?: string
  ganador?: string
  estadisticas?: EstadisticaJugador[]
}

export interface InscripcionEquipo {
  idInscripcion: number
  equipoId: number
  equipoNombre: string
  estado: EquipoEstado
  fechaInscripcion: string
}
