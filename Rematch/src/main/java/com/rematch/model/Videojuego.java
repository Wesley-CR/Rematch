package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(schema = "rematch", name = "videojuego")
@Getter @Setter @NoArgsConstructor
public class Videojuego {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_videojuego")
    @SequenceGenerator(name = "seq_videojuego", sequenceName = "rematch.seq_videojuego", allocationSize = 1)
    @Column(name = "id_juego")
    private Long idJuego;

    @Column(name = "nombre", nullable = false, unique = true, length = 200)
    private String nombre;

    @Column(name = "genero", length = 50)
    private String genero;

    @Column(name = "max_jugadores_eq", nullable = false)
    private Integer maxJugadoresEq;

    @Column(name = "min_jugadores_eq", nullable = false)
    private Integer minJugadoresEq;
}