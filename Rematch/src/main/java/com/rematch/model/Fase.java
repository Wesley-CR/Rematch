package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(schema = "rematch", name = "fase")
@Getter @Setter @NoArgsConstructor
public class Fase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_fase")
    @SequenceGenerator(name = "seq_fase", sequenceName = "rematch.seq_fase", allocationSize = 1)
    @Column(name = "id_fase")
    private Long idFase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_torneo", nullable = false)
    private Torneo torneo;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "tipo", nullable = false, length = 15)
    private String tipo;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @OneToMany(mappedBy = "fase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Partida> partidas = new ArrayList<>();
}