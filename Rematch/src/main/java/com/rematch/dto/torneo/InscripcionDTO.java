package com.rematch.dto.torneo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class InscripcionDTO {
    private Long idInscripcion;
    private Long idEquipo;
    private String nombreEquipo;
    private LocalDateTime fechaInscripcion;
    private String estado;
}
