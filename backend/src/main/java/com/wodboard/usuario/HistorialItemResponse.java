package com.wodboard.usuario;

import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import com.wodboard.enums.TipoWod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistorialItemResponse {
    private Long wodId;
    private String nombreWod;
    private TipoWod tipoWod;
    private LocalDate fechaWod;
    private LocalDateTime completadoEn;
    private Escala escala;
    private String nota;
    private Integer duracionSegundos;
    private EstadoEjecucion estado;
}
