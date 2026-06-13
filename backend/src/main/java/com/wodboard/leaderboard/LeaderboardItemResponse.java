package com.wodboard.leaderboard;

import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class LeaderboardItemResponse {
    private Integer posicion;
    private String nombre;
    private Escala escala;
    private Integer duracionSegundos;
    private EstadoEjecucion estado;
    private LocalDateTime completadoEn;
    private String nota;
}
