package com.rematch.dto.estadistica;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class EstadisticaDTO {
    private Long idEstadistica;
    private Long idPartida;
    private Long idJugador;
    private String nickname;
    private Integer kills;
    private Integer deaths;
    private Integer assists;
    private Integer danoInfligido;
    private Integer danoRecibido;
    private Integer tiempoJugadoSeg;
    private BigDecimal ratingCalculado;
    private Long idEquipo;
    private String nombreEquipo;
}