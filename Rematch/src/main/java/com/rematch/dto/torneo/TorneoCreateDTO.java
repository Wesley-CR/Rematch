package com.rematch.dto.torneo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TorneoCreateDTO {
    private String nombre;
    private Long idJuego;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String formato;
    private Integer maxEquipos;
    private BigDecimal prizePoolTotal;
}