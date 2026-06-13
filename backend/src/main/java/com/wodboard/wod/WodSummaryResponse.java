package com.wodboard.wod;

import com.wodboard.enums.TipoWod;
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
public class WodSummaryResponse {
    private Long id;
    private String nombre;
    private String diaSemana;
    private LocalDate fecha;
    private TipoWod tipo;
    private List<TipoWod> tiposBloques;
}
