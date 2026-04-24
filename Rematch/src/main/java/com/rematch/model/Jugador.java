package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(schema = "rematch", name = "jugador")
@Getter @Setter @NoArgsConstructor
public class Jugador {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_jugador")
    @SequenceGenerator(name = "seq_jugador", sequenceName = "rematch.seq_jugador", allocationSize = 1)
    @Column(name = "id_jugador")
    private Long idJugador;

    @Column(name = "nickname", nullable = false, unique = true, length = 50)
    private String nickname;

    @Column(name = "nombre_real", length = 200)
    private String nombreReal;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "pais", length = 2)
    private String pais;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_equipo")
    private Equipo equipo;

    @Column(name = "rol", length = 50)
    private String rol;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;
}