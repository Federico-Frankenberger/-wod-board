package com.wodboard.stats;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@PreAuthorize("hasRole('COACH')")
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/resumen")
    public StatsResponse resumen() {
        return statsService.obtenerResumen();
    }

    @GetMapping("/por-wod")
    public List<WodStatsDetalleResponse> porWod() {
        return statsService.obtenerPorWod();
    }
}
