package com.wodboard.stats;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsResponse {
    private long totalWodsCreados;
    private long totalCompletados;
    private double tasaParticipacionPromedio;
    private String atletaMasActivo;
    private String wodMasPopular;
}
