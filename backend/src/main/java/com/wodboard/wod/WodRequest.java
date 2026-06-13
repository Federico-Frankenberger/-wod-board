package com.wodboard.wod;

import com.wodboard.enums.TipoWod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WodRequest {

    @NotBlank
    private String nombre;

    private String descripcion;

    @NotBlank
    private String diaSemana;

    @NotNull
    private LocalDate fecha;

    @NotNull
    private TipoWod tipo;

    @Valid
    @Size(max = 4, message = "Un WOD puede tener como máximo 4 bloques")
    private List<BloqueWodRequest> bloques;
}
