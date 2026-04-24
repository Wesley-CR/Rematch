package com.rematch.service;

import com.rematch.dto.equipo.EquipoCreateDTO;
import com.rematch.dto.equipo.EquipoDTO;
import com.rematch.dto.jugador.JugadorDTO;
import com.rematch.exception.BusinessRuleException;
import com.rematch.exception.ResourceNotFoundException;
import com.rematch.model.Equipo;
import com.rematch.model.Jugador;
import com.rematch.model.Videojuego;
import com.rematch.repository.EquipoRepository;
import com.rematch.repository.JugadorRepository;
import com.rematch.repository.VideojuegoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final VideojuegoRepository juegoRepository;
    private final JugadorRepository jugadorRepository;

    public EquipoService(EquipoRepository equipoRepository, VideojuegoRepository juegoRepository,
                         JugadorRepository jugadorRepository) {
        this.equipoRepository = equipoRepository;
        this.juegoRepository = juegoRepository;
        this.jugadorRepository = jugadorRepository;
    }

    public List<EquipoDTO> listarTodos() {
        return equipoRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<EquipoDTO> listarPorJuego(Long idJuego) {
        return equipoRepository.findByJuegoIdJuego(idJuego).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public EquipoDTO obtenerPorId(Long id) {
        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipo no encontrado"));
        return toDTO(equipo);
    }

    @Transactional
    public EquipoDTO crear(EquipoCreateDTO dto) {
        if (dto.getNombre() == null || dto.getNombre().trim().isEmpty()) {
            throw new BusinessRuleException("El nombre del equipo es obligatorio");
        }

        if (equipoRepository.findByNombre(dto.getNombre()).isPresent()) {
            throw new BusinessRuleException("Ya existe un equipo con ese nombre");
        }

        if (dto.getIdJuego() == null) {
            throw new BusinessRuleException("El juego es obligatorio");
        }

        Videojuego juego = juegoRepository.findById(dto.getIdJuego())
                .orElseThrow(() -> new ResourceNotFoundException("Videojuego no encontrado"));

        Equipo equipo = new Equipo();
        equipo.setNombre(dto.getNombre());
        equipo.setJuego(juego);
        
        equipo.setFechaCreacion(dto.getFechaCreacion() != null ? dto.getFechaCreacion() : java.time.LocalDate.now());
        equipo.setEstado("ACTIVO");
        
        equipo = equipoRepository.save(equipo);
        return toDTO(equipo);
    }

    @Transactional
    public EquipoDTO actualizar(Long id, EquipoCreateDTO dto) {
        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipo no encontrado"));

        if (dto.getNombre() != null && !dto.getNombre().trim().isEmpty()) {
            var existing = equipoRepository.findByNombre(dto.getNombre());
            if (existing.isPresent() && !existing.get().getIdEquipo().equals(id)) {
                throw new BusinessRuleException("Ya existe un equipo con ese nombre");
            }
            equipo.setNombre(dto.getNombre());
        }

        if (dto.getIdJuego() != null) {
            Videojuego juego = juegoRepository.findById(dto.getIdJuego())
                    .orElseThrow(() -> new ResourceNotFoundException("Videojuego no encontrado"));
            equipo.setJuego(juego);
        }

        equipo = equipoRepository.save(equipo);
        return toDTO(equipo);
    }

    @Transactional
    public void eliminar(Long id) {
        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipo no encontrado"));

        if (!"ACTIVO".equals(equipo.getEstado())) {
            throw new BusinessRuleException("Solo se pueden eliminar equipos activos");
        }

        equipo.setEstado("ELIMINADO");
        equipoRepository.save(equipo);
    }

    private EquipoDTO toDTO(Equipo equipo) {
        EquipoDTO dto = new EquipoDTO();
        dto.setIdEquipo(equipo.getIdEquipo());
        dto.setNombre(equipo.getNombre());
        dto.setFechaCreacion(equipo.getFechaCreacion());
        dto.setEstado(equipo.getEstado());

        if (equipo.getJuego() != null) {
            dto.setIdJuego(equipo.getJuego().getIdJuego());
            dto.setNombreJuego(equipo.getJuego().getNombre());
        }

        if (equipo.getOrganizacion() != null) {
            dto.setIdOrganizacion(equipo.getOrganizacion().getIdOrganizacion());
            dto.setNombreOrganizacion(equipo.getOrganizacion().getNombre());
        }

        List<JugadorDTO> jugadores = jugadorRepository.findByEquipoId(equipo.getIdEquipo())
                .stream().map(this::jugadorToDTO).collect(Collectors.toList());
        dto.setJugadores(jugadores);

        return dto;
    }

    private JugadorDTO jugadorToDTO(Jugador j) {
        JugadorDTO dto = new JugadorDTO();
        dto.setIdJugador(j.getIdJugador());
        dto.setNickname(j.getNickname());
        dto.setNombreReal(j.getNombreReal());
        dto.setFechaNacimiento(j.getFechaNacimiento());
        dto.setPais(j.getPais());
        dto.setRol(j.getRol());
        dto.setEstado(j.getEstado());
        return dto;
    }
}