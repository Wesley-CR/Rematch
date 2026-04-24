package com.rematch.service;

import com.rematch.dto.estadistica.EstadisticaDTO;
import com.rematch.dto.partida.PartidaDTO;
import com.rematch.dto.partida.ResultadoDTO;
import com.rematch.exception.BusinessRuleException;
import com.rematch.exception.ForbiddenOperationException;
import com.rematch.exception.ResourceNotFoundException;
import com.rematch.model.Equipo;
import com.rematch.model.EstadisticaPartida;
import com.rematch.model.Fase;
import com.rematch.model.Partida;
import com.rematch.model.Torneo;
import com.rematch.repository.EquipoRepository;
import com.rematch.repository.EstadisticaPartidaRepository;
import com.rematch.repository.PartidaRepository;
import com.rematch.repository.TorneoRepository;
import com.rematch.repository.JugadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Optional;

@Service
public class PartidaService {

    private final PartidaRepository partidaRepository;
    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;
    private final TorneoRepository tournamentRepository;
    private final EstadisticaPartidaRepository estadisticaRepository;

    public PartidaService(PartidaRepository partidaRepository, EquipoRepository equipoRepository,
                         JugadorRepository jugadorRepository, TorneoRepository tournamentRepository,
                         EstadisticaPartidaRepository estadisticaRepository) {
        this.partidaRepository = partidaRepository;
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
        this.tournamentRepository = tournamentRepository;
        this.estadisticaRepository = estadisticaRepository;
    }

    public List<Partida> listarPorTorneo(Long idTorneo) {
        return partidaRepository.findByFaseIdTorneoIdTorneo(idTorneo);
    }

    public List<Partida> listarPorFase(Long idFase) {
        return partidaRepository.findByFaseIdFase(idFase);
    }

    public Partida obtenerPorId(Long id) {
        return partidaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partida no encontrada"));
    }

    @Transactional
    public Partida registrarResultado(Long idPartida, ResultadoDTO dto, String rolUsuario) {
        if (!"ARBITRO".equals(rolUsuario) && !"ORGANIZADOR".equals(rolUsuario)) {
            throw new ForbiddenOperationException("No tienes permisos para registrar resultados");
        }

        Partida partida = partidaRepository.findByIdWithLock(idPartida)
                .orElseThrow(() -> new ResourceNotFoundException("Partida no encontrada"));

        if ("FINALIZADA".equals(partida.getEstado()) || "BYE".equals(partida.getEstado())) {
            throw new BusinessRuleException("La partida ya está finalizada o es un BYE");
        }

        if (dto.getMarcadorLocal() == null || dto.getMarcadorVisitante() == null) {
            throw new BusinessRuleException("Debe especificar marcador local y visitante");
        }

        Equipo equipoGanador = null;
        if (dto.getIdGanador() != null) {
            equipoGanador = equipoRepository.findById(dto.getIdGanador())
                    .orElseThrow(() -> new ResourceNotFoundException("Equipo ganador no encontrado"));
            
            boolean esEquipoValido = (partida.getEquipoLocal() != null && 
                    partida.getEquipoLocal().getIdEquipo().equals(dto.getIdGanador())) ||
                    (partida.getEquipoVisitante() != null && 
                    partida.getEquipoVisitante().getIdEquipo().equals(dto.getIdGanador()));
            
            if (!esEquipoValido) {
                throw new BusinessRuleException("El equipo ganador no participa en esta partida");
            }
        } else {
            if (dto.getMarcadorLocal() > dto.getMarcadorVisitante()) {
                equipoGanador = partida.getEquipoLocal();
            } else if (dto.getMarcadorVisitante() > dto.getMarcadorLocal()) {
                equipoGanador = partida.getEquipoVisitante();
            }
        }

        partida.setMarcadorLocal(dto.getMarcadorLocal());
        partida.setMarcadorVisitante(dto.getMarcadorVisitante());
        partida.setEquipoGanador(equipoGanador);
        partida.setFechaRealizada(LocalDateTime.now());
        partida.setEstado("FINALIZADA");

        Partida saved = partidaRepository.save(partida);

        if (equipoGanador != null) {
            Integer rondaActual = partida.getRonda();
            Long idTorneo = partida.getFase().getTorneo().getIdTorneo();
            Long idFase = partida.getFase().getIdFase();
            Integer siguienteRonda = rondaActual + 1;

            List<Partida> siguienteRondaPartidas = partidaRepository
                    .findByTorneoAndFaseAndSiguienteRonda(idTorneo, idFase, siguienteRonda);

            if (!siguienteRondaPartidas.isEmpty()) {
                List<Partida> rondaActualPartidas = partidaRepository
                        .findByTorneoAndFaseAndSiguienteRonda(idTorneo, idFase, rondaActual);

                int indicePartidaActual = -1;
                for (int i = 0; i < rondaActualPartidas.size(); i++) {
                    if (rondaActualPartidas.get(i).getIdPartida().equals(partida.getIdPartida())) {
                        indicePartidaActual = i;
                        break;
                    }
                }

                if (indicePartidaActual >= 0) {
                    int indiceSiguienteRonda = indicePartidaActual / 2;
                    if (indiceSiguienteRonda < siguienteRondaPartidas.size()) {
                        Partida siguientePartida = siguienteRondaPartidas.get(indiceSiguienteRonda);
                        if (indicePartidaActual % 2 == 0) {
                            siguientePartida.setEquipoLocal(equipoGanador);
                        } else {
                            siguientePartida.setEquipoVisitante(equipoGanador);
                        }
                        partidaRepository.save(siguientePartida);
                    }
                }
            }
        }

        if (dto.getEstadisticas() != null && !dto.getEstadisticas().isEmpty()) {
            for (ResultadoDTO.EstadisticaInputDTO estDto : dto.getEstadisticas()) {
                if (estDto.getIdJugador() != null) {
                    var jugador = jugadorRepository.findById(estDto.getIdJugador())
                            .orElseThrow(() -> new ResourceNotFoundException("Jugador no encontrado"));
                    EstadisticaPartida estadistica = new EstadisticaPartida();
                    estadistica.setPartida(saved);
                    estadistica.setJugador(jugador);
                    estadistica.setKills(estDto.getKills());
                    estadistica.setDeaths(estDto.getDeaths());
                    estadistica.setAssists(estDto.getAssists());
                    estadistica.setDanoInfligido(estDto.getDanoInfligido());
                    estadistica.setDanoRecibido(estDto.getDanoRecibido());
                    estadistica.setTiempoJugadoSeg(estDto.getTiempoJugadoSeg());
                    double k = estDto.getKills() != null ? estDto.getKills() : 0;
                    double d = estDto.getDeaths() != null ? estDto.getDeaths() : 0;
                    double a = estDto.getAssists() != null ? estDto.getAssists() : 0;
                    double rating = Math.min(10.0, (k + a * 0.5) / Math.max(1.0, d) * 2.0);
                    estadistica.setRatingCalculado(BigDecimal.valueOf(rating).setScale(3, RoundingMode.HALF_UP));
                    estadisticaRepository.save(estadistica);
                }
            }
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public PartidaDTO obtenerDTOPorId(Long id) {
        Partida p = obtenerPorId(id);
        return toDTO(p);
    }

    private PartidaDTO toDTO(Partida p) {
        PartidaDTO dto = new PartidaDTO();
        dto.setIdPartida(p.getIdPartida());
        dto.setRonda(p.getRonda());
        dto.setEstado(p.getEstado());
        dto.setFechaProgramada(p.getFechaProgramada());
        dto.setFechaRealizada(p.getFechaRealizada());
        dto.setMarcadorLocal(p.getMarcadorLocal());
        dto.setMarcadorVisitante(p.getMarcadorVisitante());
        if (p.getFase() != null) {
            dto.setIdFase(p.getFase().getIdFase());
            dto.setNombreFase(p.getFase().getNombre());
            if (p.getFase().getTorneo() != null) {
                dto.setIdTorneo(p.getFase().getTorneo().getIdTorneo());
                dto.setNombreTorneo(p.getFase().getTorneo().getNombre());
            }
        }
        if (p.getEquipoLocal() != null) {
            dto.setIdEquipoLocal(p.getEquipoLocal().getIdEquipo());
            dto.setNombreEquipoLocal(p.getEquipoLocal().getNombre());
        }
        if (p.getEquipoVisitante() != null) {
            dto.setIdEquipoVisitante(p.getEquipoVisitante().getIdEquipo());
            dto.setNombreEquipoVisitante(p.getEquipoVisitante().getNombre());
        }
        if (p.getEquipoGanador() != null) {
            dto.setIdEquipoGanador(p.getEquipoGanador().getIdEquipo());
            dto.setNombreEquipoGanador(p.getEquipoGanador().getNombre());
        }
        List<EstadisticaDTO> estadisticas = estadisticaRepository.findByPartidaIdPartida(p.getIdPartida())
                .stream().map(e -> {
                    EstadisticaDTO ed = new EstadisticaDTO();
                    ed.setIdEstadistica(e.getIdEstadistica());
                    ed.setIdPartida(p.getIdPartida());
                    ed.setIdJugador(e.getJugador().getIdJugador());
                    ed.setNickname(e.getJugador().getNickname());
                    ed.setKills(e.getKills());
                    ed.setDeaths(e.getDeaths());
                    ed.setAssists(e.getAssists());
                    ed.setDanoInfligido(e.getDanoInfligido());
                    ed.setDanoRecibido(e.getDanoRecibido());
                    ed.setTiempoJugadoSeg(e.getTiempoJugadoSeg());
                    ed.setRatingCalculado(e.getRatingCalculado());
                    if (e.getJugador().getEquipo() != null) {
                        ed.setIdEquipo(e.getJugador().getEquipo().getIdEquipo());
                        ed.setNombreEquipo(e.getJugador().getEquipo().getNombre());
                    }
                    return ed;
                }).collect(Collectors.toList());
        dto.setEstadisticas(estadisticas);
        return dto;
    }

    public boolean esFinalDelTorneo(Long idPartida) {
        Partida partida = partidaRepository.findById(idPartida)
                .orElseThrow(() -> new ResourceNotFoundException("Partida no encontrada"));

        Long idTorneo = partida.getFase().getTorneo().getIdTorneo();
        Integer ronda = partida.getRonda();

        List<Partida> ultimasPartidas = partidaRepository.findFinalizadasByTorneoId(idTorneo);
        
        if (ultimasPartidas.isEmpty()) {
            return false;
        }

        Integer maximaRonda = ultimasPartidas.stream()
                .map(Partida::getRonda)
                .max(Integer::compare)
                .orElse(0);

        return ronda.equals(maximaRonda) && "ELIMINACION".equals(partida.getFase().getTipo());
    }
}