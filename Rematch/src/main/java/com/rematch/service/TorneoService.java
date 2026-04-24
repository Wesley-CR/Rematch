package com.rematch.service;

import com.rematch.dto.partida.PartidaDTO;
import com.rematch.dto.torneo.InscripcionDTO;
import com.rematch.dto.torneo.TorneoCreateDTO;
import com.rematch.dto.torneo.TorneoDTO;
import com.rematch.dto.torneo.TorneoUpdateDTO;
import com.rematch.exception.BusinessRuleException;
import com.rematch.exception.ForbiddenOperationException;
import com.rematch.exception.ResourceNotFoundException;
import com.rematch.model.Equipo;
import com.rematch.model.Fase;
import com.rematch.model.InscripcionTorneo;
import com.rematch.model.Torneo;
import com.rematch.model.Videojuego;
import com.rematch.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TorneoService {

    private final TorneoRepository torneoRepository;
    private final VideojuegoRepository juegoRepository;
    private final InscripcionTorneoRepository inscripcionRepository;
    private final FaseRepository faseRepository;
    private final BracketService bracketService;
    private final AuditoriaService auditoriaService;
    private final EquipoRepository equipoRepository;
    private final PartidaRepository partidaRepository;
    private final EstadisticaPartidaRepository estadisticaRepository;

    public TorneoService(TorneoRepository torneoRepository, VideojuegoRepository juegoRepository,
                      InscripcionTorneoRepository inscripcionRepository, FaseRepository faseRepository,
                      BracketService bracketService, AuditoriaService auditoriaService,
                      EquipoRepository equipoRepository, PartidaRepository partidaRepository,
                      EstadisticaPartidaRepository estadisticaRepository) {
        this.torneoRepository = torneoRepository;
        this.juegoRepository = juegoRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.faseRepository = faseRepository;
        this.bracketService = bracketService;
        this.auditoriaService = auditoriaService;
        this.equipoRepository = equipoRepository;
        this.partidaRepository = partidaRepository;
        this.estadisticaRepository = estadisticaRepository;
    }

    public Page<TorneoDTO> listarTodos(Pageable pageable) {
        Page<Torneo> page = torneoRepository.findPageWithVideojuego(pageable);

        List<Long> ids = page.getContent().stream().map(Torneo::getIdTorneo).collect(Collectors.toList());
        Map<Long, Long> inscritosPorTorneo = ids.isEmpty() ? Map.of() :
                inscripcionRepository.countConfirmadasByTorneoIds(ids)
                        .stream().collect(Collectors.toMap(
                                r -> ((Number) r[0]).longValue(),
                                r -> ((Number) r[1]).longValue()));

        return page.map(t -> toListDTO(t, inscritosPorTorneo));
    }

    private TorneoDTO toListDTO(Torneo torneo, Map<Long, Long> inscritosPorTorneo) {
        TorneoDTO dto = new TorneoDTO();
        dto.setIdTorneo(torneo.getIdTorneo());
        dto.setNombre(torneo.getNombre());
        dto.setIdJuego(torneo.getVideojuego().getIdJuego());
        dto.setNombreJuego(torneo.getVideojuego().getNombre());
        dto.setFechaInicio(torneo.getFechaInicio());
        dto.setFechaFin(torneo.getFechaFin());
        dto.setFormato(torneo.getFormato());
        dto.setMaxEquipos(torneo.getMaxEquipos());
        dto.setEstado(torneo.getEstado());
        dto.setPrizePoolTotal(torneo.getPrizePoolTotal());
        dto.setEquiposInscritos(inscritosPorTorneo.getOrDefault(torneo.getIdTorneo(), 0L).intValue());
        dto.setInscripciones(List.of());
        return dto;
    }

    public TorneoDTO obtenerPorId(Long id) {
        return toDTO(torneoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Torneo no encontrado")));
    }

    public List<InscripcionDTO> listarInscripciones(Long idTorneo) {
        return inscripcionRepository.findByTorneoId(idTorneo).stream()
                .map(i -> {
                    InscripcionDTO dto = new InscripcionDTO();
                    dto.setIdInscripcion(i.getIdInscripcion());
                    dto.setIdEquipo(i.getEquipo().getIdEquipo());
                    dto.setNombreEquipo(i.getEquipo().getNombre());
                    dto.setFechaInscripcion(i.getFechaInscripcion());
                    dto.setEstado(i.getEstado());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public TorneoDTO crear(TorneoCreateDTO dto) {
        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessRuleException("La fecha fin debe ser posterior a la fecha inicio");
        }

        Videojuego juego = juegoRepository.findById(dto.getIdJuego())
                .orElseThrow(() -> new ResourceNotFoundException("Videojuego no encontrado"));

        if (torneoRepository.findByNombre(dto.getNombre()).isPresent()) {
            throw new BusinessRuleException("Ya existe un torneo con ese nombre");
        }

        Torneo torneo = new Torneo();
        torneo.setNombre(dto.getNombre());
        torneo.setVideojuego(juego);
        torneo.setFechaInicio(dto.getFechaInicio());
        torneo.setFechaFin(dto.getFechaFin());
        torneo.setFormato(dto.getFormato());
        torneo.setMaxEquipos(dto.getMaxEquipos());
        torneo.setEstado("BORRADOR");
        torneo.setPrizePoolTotal(dto.getPrizePoolTotal());

        torneo = torneoRepository.save(torneo);
        return toDTO(torneo);
    }

    @Transactional
    public TorneoDTO actualizar(Long id, TorneoUpdateDTO dto, String rolUsuario) {
        Torneo torneo = findByIdWithLock(id);
        
        boolean puedeEditarTodo = "ORGANIZADOR".equals(rolUsuario);
        boolean puedeEditarParcial = "ARBITRO".equals(rolUsuario);
        
        if (!puedeEditarTodo && !puedeEditarParcial) {
            throw new ForbiddenOperationException("Sin permisos para editar este torneo");
        }

        if (dto.getNombre() != null && puedeEditarTodo) {
            torneo.setNombre(dto.getNombre());
        }
        if (dto.getFechaInicio() != null) {
            torneo.setFechaInicio(dto.getFechaInicio());
        }
        if (dto.getFechaFin() != null) {
            torneo.setFechaFin(dto.getFechaFin());
        }
        if (dto.getFormato() != null && puedeEditarTodo) {
            torneo.setFormato(dto.getFormato());
        }
        if (dto.getMaxEquipos() != null && puedeEditarTodo) {
            torneo.setMaxEquipos(dto.getMaxEquipos());
        }
        if (dto.getEstado() != null) {
            torneo.setEstado(dto.getEstado());
        }
        if (dto.getPrizePoolTotal() != null && puedeEditarTodo) {
            torneo.setPrizePoolTotal(dto.getPrizePoolTotal());
        }

        if (dto.getFechaFin() != null && dto.getFechaInicio() != null) {
            if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
                throw new BusinessRuleException("La fecha fin debe ser posterior a la fecha inicio");
            }
        }

        torneo = torneoRepository.save(torneo);
        return toDTO(torneo);
    }

@Transactional
    public void eliminar(Long id) {
        Torneo torneo = findByIdWithLock(id);
        
        List<String> estadosEliminables = List.of("BORRADOR", "INSCRIPCIONES_ABIERTAS");
        if (!estadosEliminables.contains(torneo.getEstado())) {
            throw new BusinessRuleException("No se puede eliminar un torneo en estado: " + torneo.getEstado());
        }
        
        torneoRepository.delete(torneo);
    }

    @Transactional
    public void inscribirEquipo(Long idTorneo, Long idEquipo) {
        Torneo torneo = findByIdWithLock(idTorneo);
        
        if (!torneo.getEstado().equals("INSCRIPCIONES_ABIERTAS")) {
            throw new BusinessRuleException("Las inscripciones no están abiertas");
        }
        
        int inscritos = inscripcionRepository.countByTorneoIdAndEstadoConfirmado(idTorneo);
        if (inscritos >= torneo.getMaxEquipos()) {
            throw new BusinessRuleException("El torneo está lleno");
        }
        
        if (inscripcionRepository.findByTorneoIdAndEquipoId(idTorneo, idEquipo).isPresent()) {
            throw new BusinessRuleException("El equipo ya está inscrito");
        }
        
        InscripcionTorneo inscripcion = new InscripcionTorneo();
        inscripcion.setTorneo(torneo);
        inscripcion.setEquipo(equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new ResourceNotFoundException("Equipo no encontrado")));
        inscripcion.setFechaInscripcion(java.time.LocalDateTime.now());
        inscripcion.setEstado("CONFIRMADO");
        
        inscripcionRepository.save(inscripcion);
    }

    @Transactional
    public void descalificarInscripcion(Long idTorneo, Long idInscripcion) {
        InscripcionTorneo inscripcion = inscripcionRepository.findById(idInscripcion)
                .orElseThrow(() -> new ResourceNotFoundException("Inscripcion no encontrada"));
        
        if (!inscripcion.getTorneo().getIdTorneo().equals(idTorneo)) {
            throw new ResourceNotFoundException("Inscripcion no encontrada en este torneo");
        }
        
        inscripcion.setEstado("DESCALIFICADO");
        inscripcionRepository.save(inscripcion);
    }

    @Transactional
    public void reconfirmarInscripcion(Long idTorneo, Long idInscripcion) {
        InscripcionTorneo inscripcion = inscripcionRepository.findById(idInscripcion)
                .orElseThrow(() -> new ResourceNotFoundException("Inscripcion no encontrada"));
        
        if (!inscripcion.getTorneo().getIdTorneo().equals(idTorneo)) {
            throw new ResourceNotFoundException("Inscripcion no encontrada en este torneo");
        }
        
        inscripcion.setEstado("CONFIRMADO");
        inscripcionRepository.save(inscripcion);
    }

    @Transactional
    public void generarBracket(Long idTorneo) {
        Torneo torneo = findByIdWithLock(idTorneo);
        
        if (!torneo.getEstado().equals("LISTO_PARA_INICIAR")) {
            throw new BusinessRuleException("El torneo no está listo para iniciar");
        }
        
        List<InscripcionTorneo> inscripciones = inscripcionRepository.findByTorneoIdAndEstado(idTorneo, "CONFIRMADO");
        
        if (inscripciones.isEmpty()) {
            throw new BusinessRuleException("No hay equipos inscritos confirmados");
        }
        
        List<Equipo> equipos = inscripciones.stream()
                .map(InscripcionTorneo::getEquipo)
                .collect(Collectors.toList());
        
        bracketService.generarBracket(torneo, equipos);
    }

    private Torneo findByIdWithLock(Long id) {
        return torneoRepository.findByIdWithLock(id)
                .orElseThrow(() -> new ResourceNotFoundException("Torneo no encontrado"));
    }

    private TorneoDTO toDTO(Torneo torneo) {
        List<InscripcionDTO> inscripciones = listarInscripciones(torneo.getIdTorneo());

        TorneoDTO dto = new TorneoDTO();
        dto.setIdTorneo(torneo.getIdTorneo());
        dto.setNombre(torneo.getNombre());
        dto.setIdJuego(torneo.getVideojuego().getIdJuego());
        dto.setNombreJuego(torneo.getVideojuego().getNombre());
        dto.setFechaInicio(torneo.getFechaInicio());
        dto.setFechaFin(torneo.getFechaFin());
        dto.setFormato(torneo.getFormato());
        dto.setMaxEquipos(torneo.getMaxEquipos());
        dto.setEstado(torneo.getEstado());
        dto.setPrizePoolTotal(torneo.getPrizePoolTotal());
        dto.setEquiposInscritos((int) inscripciones.stream().filter(i -> "CONFIRMADO".equals(i.getEstado())).count());
        dto.setInscripciones(inscripciones);

        List<PartidaDTO> partidas = partidaRepository.findByFaseTorneoIdTorneo(torneo.getIdTorneo())
                .stream().map(p -> {
                    PartidaDTO pd = new PartidaDTO();
                    pd.setIdPartida(p.getIdPartida());
                    pd.setRonda(p.getRonda());
                    pd.setEstado(p.getEstado());
                    pd.setFechaProgramada(p.getFechaProgramada());
                    pd.setMarcadorLocal(p.getMarcadorLocal());
                    pd.setMarcadorVisitante(p.getMarcadorVisitante());
                    if (p.getEquipoLocal() != null) {
                        pd.setIdEquipoLocal(p.getEquipoLocal().getIdEquipo());
                        pd.setNombreEquipoLocal(p.getEquipoLocal().getNombre());
                    }
                    if (p.getEquipoVisitante() != null) {
                        pd.setIdEquipoVisitante(p.getEquipoVisitante().getIdEquipo());
                        pd.setNombreEquipoVisitante(p.getEquipoVisitante().getNombre());
                    }
                    if (p.getEquipoGanador() != null) {
                        pd.setIdEquipoGanador(p.getEquipoGanador().getIdEquipo());
                        pd.setNombreEquipoGanador(p.getEquipoGanador().getNombre());
                    }
                    return pd;
                }).collect(Collectors.toList());
        dto.setPartidas(partidas);

        return dto;
    }
}