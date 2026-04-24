package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(schema = "rematch", name = "grupo")
@Getter @Setter @NoArgsConstructor
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_grupo")
    @SequenceGenerator(name = "seq_grupo", sequenceName = "rematch.seq_grupo", allocationSize = 1)
    @Column(name = "id_grupo")
    private Long idGrupo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fase", nullable = false)
    private Fase fase;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "max_equipos", nullable = false)
    private Integer maxEquipos;
}