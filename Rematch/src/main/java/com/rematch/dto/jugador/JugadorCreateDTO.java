package com.rematch.dto.jugador;

import lombok.Data;
import java.time.LocalDate;

@Data
public class JugadorCreateDTO {
    private String nickname;
    private String nombreReal;
    private LocalDate fechaNacimiento;
    private String pais;
    private Long idEquipo;
    private String rol;
}