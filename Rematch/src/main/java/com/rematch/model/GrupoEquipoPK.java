package com.rematch.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode
public class GrupoEquipoPK implements Serializable {

    @Column(name = "id_grupo")
    private Long idGrupo;

    @Column(name = "id_equipo")
    private Long idEquipo;
}