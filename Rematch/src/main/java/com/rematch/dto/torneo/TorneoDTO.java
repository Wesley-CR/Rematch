package com.rematch.dto.torneo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class TorneoDTO {
    private Long idTorneo;
    private String nombre;
    private Long idJuego;
    private String nombreJuego;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String formato;
    private Integer maxEquipos;
    private String estado;
    private BigDecimal prizePoolTotal;
    private Integer equiposInscritos;
    private List<InscripcionDTO> inscripciones;
    private List<com.rematch.dto.partida.PartidaDTO> partidas;
}