package com.rematch.dto.jugador;

import lombok.Data;
import java.time.LocalDate;

@Data
public class JugadorDTO {
    private Long idJugador;
    private String nickname;
    private String nombreReal;
    private LocalDate fechaNacimiento;
    private String pais;
    private Long idEquipo;
    private String nombreEquipo;
    private String rol;
    private String estado;
    private Double kda;
    private Long partidasJugadas;
    private Long torneosParticipados;
}