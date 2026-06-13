package com.wodboard.wod;

import com.wodboard.enums.TipoWod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BloqueWodResponse {
    private Long id;
    private Integer orden;
    private String nombre;
    private TipoWod tipo;
    private String descripcion;
    private String observaciones;
    private String duracion;
}
