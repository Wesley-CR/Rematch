package com.rematch.dto.equipo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class EquipoCreateDTO {
    private String nombre;
    private Long idOrganizacion;
    private Long idJuego;
    private LocalDate fechaCreacion;
}