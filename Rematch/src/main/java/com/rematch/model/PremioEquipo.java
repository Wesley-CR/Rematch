package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(schema = "rematch", name = "premio_equipo")
@Getter @Setter @NoArgsConstructor
public class PremioEquipo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_premio")
    @SequenceGenerator(name = "seq_premio", sequenceName = "rematch.seq_premio", allocationSize = 1)
    @Column(name = "id_premio")
    private Long idPremio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_torneo", nullable = false)
    private Torneo torneo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_equipo", nullable = false)
    private Equipo equipo;

    @Column(name = "posicion_final", nullable = false)
    private Integer posicionFinal;

    @Column(name = "monto_premio", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoPremio;
}