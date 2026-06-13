package com.wodboard.leaderboard;

import com.wodboard.enums.Escala;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/diario")
    public List<LeaderboardItemResponse> diario(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Escala escala) {
        return leaderboardService.obtenerDiario(fecha != null ? fecha : LocalDate.now(), escala);
    }

    @GetMapping("/mensual")
    public List<RankingMensualItemResponse> mensual(
            @RequestParam(required = false, defaultValue = "0") int anio,
            @RequestParam(required = false, defaultValue = "0") int mes,
            @RequestParam(required = false) Escala escala) {
        LocalDate hoy = LocalDate.now();
        int a = anio > 0 ? anio : hoy.getYear();
        int m = mes > 0 ? mes : hoy.getMonthValue();
        return leaderboardService.obtenerMensual(a, m, escala);
    }
}
