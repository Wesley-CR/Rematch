package com.rematch.dto.torneo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TorneoUpdateDTO {
    private String nombre;
    private Long idJuego;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String formato;
    private Integer maxEquipos;
    private String estado;
    private BigDecimal prizePoolTotal;
}