package com.wodboard.stats;

import com.wodboard.enums.TipoWod;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class WodStatsDetalleResponse {
    private Long id;
    private String nombre;
    private LocalDate fecha;
    private TipoWod tipo;
    private Long totalCompletados;
    private Long cantidadRX;
    private Long cantidadScaled;
}
