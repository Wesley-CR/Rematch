package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(schema = "rematch", name = "inscripcion_torneo")
@Getter @Setter @NoArgsConstructor
public class InscripcionTorneo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_inscripcion")
    @SequenceGenerator(name = "seq_inscripcion", sequenceName = "rematch.seq_inscripcion", allocationSize = 1)
    @Column(name = "id_inscripcion")
    private Long idInscripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_torneo", nullable = false)
    private Torneo torneo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_equipo", nullable = false)
    private Equipo equipo;

    @Column(name = "fecha_inscripcion", nullable = false)
    private LocalDateTime fechaInscripcion;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;
}