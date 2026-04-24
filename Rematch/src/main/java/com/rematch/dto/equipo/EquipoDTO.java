package com.rematch.dto.equipo;

import com.rematch.dto.jugador.JugadorDTO;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class EquipoDTO {
    private Long idEquipo;
    private String nombre;
    private Long idOrganizacion;
    private String nombreOrganizacion;
    private Long idJuego;
    private String nombreJuego;
    private LocalDate fechaCreacion;
    private String estado;
    private List<JugadorDTO> jugadores;
}