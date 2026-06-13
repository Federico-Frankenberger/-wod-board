package com.wodboard.wod;

import com.wodboard.enums.TipoWod;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BloqueWodRequest {

    @NotBlank
    private String nombre;

    private TipoWod tipo;

    @NotBlank
    private String descripcion;

    private String observaciones;

    private String duracion;
}
