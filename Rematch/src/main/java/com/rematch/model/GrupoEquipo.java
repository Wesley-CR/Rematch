package com.rematch.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(schema = "rematch", name = "grupo_equipo")
@Getter @Setter @NoArgsConstructor
public class GrupoEquipo {

    @EmbeddedId
    private GrupoEquipoPK id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idGrupo")
    @JoinColumn(name = "id_grupo")
    private Grupo grupo;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idEquipo")
    @JoinColumn(name = "id_equipo")
    private Equipo equipo;
}