package com.wodboard.wod;

import com.wodboard.enums.Escala;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WodCompletadoResponse {
    private Long id;
    private Long wodId;
    private Long usuarioId;
    private LocalDateTime completadoEn;
    private Escala escala;
    private String nota;
    private Integer duracionSegundos;
    private com.wodboard.enums.EstadoEjecucion estado;
}
