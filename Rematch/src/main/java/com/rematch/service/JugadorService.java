package com.rematch.service;

import com.rematch.dto.jugador.JugadorCreateDTO;
import com.rematch.dto.jugador.JugadorDTO;
import com.rematch.exception.BusinessRuleException;
import com.rematch.exception.ResourceNotFoundException;
import com.rematch.model.Equipo;
import com.rematch.model.Jugador;
import com.rematch.repository.EquipoRepository;
import com.rematch.repository.EstadisticaPartidaRepository;
import com.rematch.repository.JugadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JugadorService {

    private final JugadorRepository jugadorRepository;
    private final EquipoRepository equipoRepository;
    private final EstadisticaPartidaRepository estadisticaRepository;

    public JugadorService(JugadorRepository jugadorRepository, EquipoRepository equipoRepository,
                          EstadisticaPartidaRepository estadisticaRepository) {
        this.jugadorRepository = jugadorRepository;
        this.equipoRepository = equipoRepository;
        this.estadisticaRepository = estadisticaRepository;
    }

    public List<JugadorDTO> listarTodos() {
        return jugadorRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<JugadorDTO> listarPorEquipo(Long idEquipo) {
        return jugadorRepository.findByEquipoId(idEquipo).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public JugadorDTO obtenerPorId(Long id) {
        Jugador jugador = jugadorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jugador no encontrado"));
        JugadorDTO dto = toDTO(jugador);
        dto.setKda(estadisticaRepository.findAverageKdaByJugadorId(id));
        dto.setPartidasJugadas(estadisticaRepository.countPartidasByJugadorId(id));
        dto.setTorneosParticipados(estadisticaRepository.countTorneosByJugadorId(id));
        return dto;
    }

    public JugadorDTO obtenerPorNickname(String nickname) {
        Jugador jugador = jugadorRepository.findByNickname(nickname)
                .orElseThrow(() -> new ResourceNotFoundException("Jugador no encontrado"));
        return toDTO(jugador);
    }

    @Transactional
    public JugadorDTO crear(JugadorCreateDTO dto) {
        if (dto.getNickname() == null || dto.getNickname().trim().isEmpty()) {
            throw new BusinessRuleException("El nickname es obligatorio");
        }

        if (jugadorRepository.findByNickname(dto.getNickname()).isPresent()) {
            throw new BusinessRuleException("Ya existe un jugador con ese nickname");
        }

        Jugador jugador = new Jugador();
        jugador.setNickname(dto.getNickname());
        
        if (dto.getNombreReal() != null) {
            jugador.setNombreReal(dto.getNombreReal());
        }
        
        if (dto.getFechaNacimiento() != null) {
            jugador.setFechaNacimiento(dto.getFechaNacimiento());
        }
        
        if (dto.getPais() != null) {
            jugador.setPais(dto.getPais());
        }
        
        if (dto.getIdEquipo() != null) {
            Equipo equipo = equipoRepository.findById(dto.getIdEquipo())
                    .orElseThrow(() -> new ResourceNotFoundException("Equipo no encontrado"));
            if (!"ACTIVO".equals(equipo.getEstado())) {
                throw new BusinessRuleException("No se puede añadir un jugador a un equipo inactivo");
            }
            jugador.setEquipo(equipo);
        }
        
        if (dto.getRol() != null) {
            jugador.setRol(dto.getRol());
        }
        
        jugador.setEstado("ACTIVO");
        
        jugador = jugadorRepository.save(jugador);
        return toDTO(jugador);
    }

    @Transactional
    public JugadorDTO actualizar(Long id, JugadorCreateDTO dto) {
        Jugador jugador = jugadorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jugador no encontrado"));

        if (dto.getNickname() != null && !dto.getNickname().trim().isEmpty()) {
            var existing = jugadorRepository.findByNickname(dto.getNickname());
            if (existing.isPresent() && !existing.get().getIdJugador().equals(id)) {
                throw new BusinessRuleException("Ya existe un jugador con ese nickname");
            }
            jugador.setNickname(dto.getNickname());
        }

        if (dto.getNombreReal() != null) {
            jugador.setNombreReal(dto.getNombreReal());
        }

        if (dto.getFechaNacimiento() != null) {
            jugador.setFechaNacimiento(dto.getFechaNacimiento());
        }

        if (dto.getPais() != null) {
            jugador.setPais(dto.getPais());
        }

        if (dto.getRol() != null) {
            jugador.setRol(dto.getRol());
        }

        if (dto.getIdEquipo() != null) {
            Equipo equipo = equipoRepository.findById(dto.getIdEquipo())
                    .orElseThrow(() -> new ResourceNotFoundException("Equipo no encontrado"));
            if (!"ACTIVO".equals(equipo.getEstado())) {
                throw new BusinessRuleException("No se puede asignar un jugador a un equipo inactivo");
            }
            if (jugador.getEquipo() != null && !jugador.getEquipo().getIdEquipo().equals(dto.getIdEquipo())) {
                throw new BusinessRuleException("No se puede cambiar de equipo una vez asignado");
            }
            jugador.setEquipo(equipo);
        }

        jugador = jugadorRepository.save(jugador);
        return toDTO(jugador);
    }

    @Transactional
    public void eliminar(Long id) {
        Jugador jugador = jugadorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jugador no encontrado"));

        if (!"ACTIVO".equals(jugador.getEstado())) {
            throw new BusinessRuleException("Solo se pueden eliminar jugadores activos");
        }

        jugador.setEstado("ELIMINADO");
        jugadorRepository.save(jugador);
    }

    private JugadorDTO toDTO(Jugador jugador) {
        JugadorDTO dto = new JugadorDTO();
        dto.setIdJugador(jugador.getIdJugador());
        dto.setNickname(jugador.getNickname());
        dto.setNombreReal(jugador.getNombreReal());
        dto.setFechaNacimiento(jugador.getFechaNacimiento());
        dto.setPais(jugador.getPais());
        dto.setRol(jugador.getRol());
        dto.setEstado(jugador.getEstado());
        
        if (jugador.getEquipo() != null) {
            dto.setIdEquipo(jugador.getEquipo().getIdEquipo());
            dto.setNombreEquipo(jugador.getEquipo().getNombre());
        }
        
        return dto;
    }
}