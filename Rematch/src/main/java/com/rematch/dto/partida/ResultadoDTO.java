package com.rematch.dto.partida;

import lombok.Data;
import java.util.List;

@Data
public class ResultadoDTO {
    private Long idGanador;
    private Integer marcadorLocal;
    private Integer marcadorVisitante;
    private List<EstadisticaInputDTO> estadisticas;
    
    @Data
    public static class EstadisticaInputDTO {
        private Long idJugador;
        private Integer kills;
        private Integer deaths;
        private Integer assists;
        private Integer danoInfligido;
        private Integer danoRecibido;
        private Integer tiempoJugadoSeg;
    }
}