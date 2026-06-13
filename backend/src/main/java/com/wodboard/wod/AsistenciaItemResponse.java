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
public class AsistenciaItemResponse {
    private String nombre;
    private String email;
    private LocalDateTime completadoEn;
    private Escala escala;
}
