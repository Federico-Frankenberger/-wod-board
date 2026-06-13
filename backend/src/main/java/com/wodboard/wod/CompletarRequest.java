package com.wodboard.wod;

import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompletarRequest {
    @NotNull
    private Escala escala;

    @Size(max = 500)
    private String nota;

    private Integer duracionSegundos;

    private EstadoEjecucion estado;
}
