package com.wodboard.leaderboard;

import com.wodboard.enums.Escala;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RankingMensualItemResponse {
    private int posicion;
    private String nombre;
    private Escala escala;
    private int puntos;
    private int wodsCompletados;
    private Double promedioDuracionSegundos;
}
