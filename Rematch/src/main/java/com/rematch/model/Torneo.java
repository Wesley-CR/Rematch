package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(schema = "rematch", name = "torneo")
@Getter @Setter @NoArgsConstructor
public class Torneo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_torneo")
    @SequenceGenerator(name = "seq_torneo", sequenceName = "rematch.seq_torneo", allocationSize = 1)
    @Column(name = "id_torneo")
    private Long idTorneo;

    @Column(name = "nombre", nullable = false, unique = true, length = 200)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_juego", nullable = false)
    private Videojuego videojuego;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "formato", nullable = false, length = 30)
    private String formato;

    @Column(name = "max_equipos", nullable = false)
    private Integer maxEquipos;

    @Column(name = "estado", nullable = false, length = 25)
    private String estado;

    @Column(name = "prize_pool_total", precision = 12, scale = 2)
    private BigDecimal prizePoolTotal;

    @OneToMany(mappedBy = "torneo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Fase> fases = new ArrayList<>();

    @OneToMany(mappedBy = "torneo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InscripcionTorneo> inscripciones = new ArrayList<>();
}