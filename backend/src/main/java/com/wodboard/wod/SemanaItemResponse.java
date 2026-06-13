package com.wodboard.wod;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SemanaItemResponse {
    private LocalDate fecha;
    private String diaSemana;
    private WodSummaryResponse wod;
}
