package com.rematch.dto.partida;

import com.rematch.dto.estadistica.EstadisticaDTO;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PartidaDTO {
    private Long idPartida;
    private Long idFase;
    private String nombreFase;
    private Long idTorneo;
    private String nombreTorneo;
    private Long idGrupo;
    private String nombreGrupo;
    private Long idEquipoLocal;
    private String nombreEquipoLocal;
    private Long idEquipoVisitante;
    private String nombreEquipoVisitante;
    private Long idEquipoGanador;
    private String nombreEquipoGanador;
    private LocalDateTime fechaProgramada;
    private LocalDateTime fechaRealizada;
    private String estado;
    private Integer ronda;
    private Integer marcadorLocal;
    private Integer marcadorVisitante;
    private List<EstadisticaDTO> estadisticas;
}