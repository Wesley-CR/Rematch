package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(schema = "rematch", name = "partida")
@Getter @Setter @NoArgsConstructor
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_partida")
    @SequenceGenerator(name = "seq_partida", sequenceName = "rematch.seq_partida", allocationSize = 1)
    @Column(name = "id_partida")
    private Long idPartida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fase", nullable = false)
    private Fase fase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_grupo")
    private Grupo grupo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_equipo_local")
    private Equipo equipoLocal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_equipo_visitante")
    private Equipo equipoVisitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_equipo_ganador")
    private Equipo equipoGanador;

    @Column(name = "fecha_programada", nullable = false)
    private LocalDateTime fechaProgramada;

    @Column(name = "fecha_realizada")
    private LocalDateTime fechaRealizada;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "ronda", nullable = false)
    private Integer ronda;

    @Column(name = "marcador_local")
    private Integer marcadorLocal;

    @Column(name = "marcador_visitante")
    private Integer marcadorVisitante;
}