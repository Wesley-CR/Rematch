package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(schema = "rematch", name = "organizacion")
@Getter @Setter @NoArgsConstructor
public class Organizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_organizacion")
    @SequenceGenerator(name = "seq_organizacion", sequenceName = "rematch.seq_organizacion", allocationSize = 1)
    @Column(name = "id_organizacion")
    private Long idOrganizacion;

    @Column(name = "nombre", nullable = false, unique = true, length = 200)
    private String nombre;

    @Column(name = "pais", length = 2)
    private String pais;

    @Column(name = "fecha_fundacion")
    private LocalDate fechaFundacion;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;
}