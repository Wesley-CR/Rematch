package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(schema = "rematch", name = "estadistica_partida")
@Getter @Setter @NoArgsConstructor
public class EstadisticaPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_estadistica")
    @SequenceGenerator(name = "seq_estadistica", sequenceName = "rematch.seq_estadistica", allocationSize = 1)
    @Column(name = "id_estadistica")
    private Long idEstadistica;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_partida", nullable = false)
    private Partida partida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_jugador", nullable = false)
    private Jugador jugador;

    @Column(name = "kills")
    private Integer kills;

    @Column(name = "deaths")
    private Integer deaths;

    @Column(name = "assists")
    private Integer assists;

    @Column(name = "dano_infligido")
    private Integer danoInfligido;

    @Column(name = "dano_recibido")
    private Integer danoRecibido;

    @Column(name = "tiempo_jugado_seg")
    private Integer tiempoJugadoSeg;

    @Column(name = "rating_calculado", precision = 6, scale = 3)
    private BigDecimal ratingCalculado;
}