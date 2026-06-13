package com.wodboard.leaderboard;

import com.wodboard.entity.WodCompletado;
import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import com.wodboard.repository.WodCompletadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final WodCompletadoRepository wodCompletadoRepository;

    @Transactional(readOnly = true)
    public List<LeaderboardItemResponse> obtenerDiario(LocalDate fecha, Escala escalaFiltro) {
        List<WodCompletado> records = wodCompletadoRepository.findByWodFecha(fecha);

        if (escalaFiltro != null) {
            records = records.stream().filter(r -> r.getEscala() == escalaFiltro).toList();
        }

        List<WodCompletado> completados = records.stream()
            .filter(r -> r.getEstado() == null || r.getEstado() == EstadoEjecucion.COMPLETADO)
            .sorted(Comparator.comparing(WodCompletado::getDuracionSegundos,
                Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();

        List<WodCompletado> abandonados = records.stream()
            .filter(r -> r.getEstado() == EstadoEjecucion.ABANDONADO)
            .toList();

        List<LeaderboardItemResponse> result = new ArrayList<>();
        int posicion = 1;
        for (WodCompletado wc : completados) {
            result.add(toItem(wc, posicion++));
        }
        for (WodCompletado wc : abandonados) {
            result.add(toItem(wc, null));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<RankingMensualItemResponse> obtenerMensual(int anio, int mes, Escala escalaFiltro) {
        LocalDate inicio = LocalDate.of(anio, mes, 1);
        LocalDate fin = inicio.withDayOfMonth(inicio.lengthOfMonth());

        List<WodCompletado> completados = wodCompletadoRepository.findCompletadosEntreFechas(inicio, fin);

        if (escalaFiltro != null) {
            completados = completados.stream().filter(r -> r.getEscala() == escalaFiltro).toList();
        }

        Map<LocalDate, List<WodCompletado>> porFecha = completados.stream()
            .collect(Collectors.groupingBy(wc -> wc.getWod().getFecha()));

        Map<Long, Integer> puntos = new HashMap<>();
        Map<Long, String> nombres = new HashMap<>();
        Map<Long, Escala> escalas = new HashMap<>();
        Map<Long, Integer> wods = new HashMap<>();
        Map<Long, List<Integer>> duraciones = new HashMap<>();

        for (List<WodCompletado> grupo : porFecha.values()) {
            List<WodCompletado> rankingWod = grupo.stream()
                .sorted(Comparator.comparing(WodCompletado::getDuracionSegundos,
                    Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

            for (int i = 0; i < rankingWod.size(); i++) {
                WodCompletado wc = rankingWod.get(i);
                Long userId = wc.getUsuario().getId();
                puntos.merge(userId, puntosParaPosicion(i + 1), Integer::sum);
                nombres.put(userId, wc.getUsuario().getNombre());
                escalas.put(userId, wc.getEscala());
                wods.merge(userId, 1, Integer::sum);
                if (wc.getDuracionSegundos() != null) {
                    duraciones.computeIfAbsent(userId, k -> new ArrayList<>()).add(wc.getDuracionSegundos());
                }
            }
        }

        List<Map.Entry<Long, Integer>> ordenados = new ArrayList<>(puntos.entrySet());
        ordenados.sort(Map.Entry.<Long, Integer>comparingByValue().reversed());

        List<RankingMensualItemResponse> result = new ArrayList<>();
        int pos = 1;
        for (Map.Entry<Long, Integer> entry : ordenados) {
            Long userId = entry.getKey();
            List<Integer> durs = duraciones.getOrDefault(userId, List.of());
            Double promedio = durs.isEmpty() ? null : durs.stream().mapToInt(i -> i).average().orElse(0);
            result.add(RankingMensualItemResponse.builder()
                .posicion(pos++)
                .nombre(nombres.get(userId))
                .escala(escalas.get(userId))
                .puntos(entry.getValue())
                .wodsCompletados(wods.get(userId))
                .promedioDuracionSegundos(promedio)
                .build());
        }
        return result;
    }

    private int puntosParaPosicion(int pos) {
        return switch (pos) {
            case 1 -> 10;
            case 2 -> 8;
            case 3 -> 6;
            case 4 -> 5;
            case 5 -> 4;
            case 6 -> 3;
            case 7 -> 2;
            default -> 1;
        };
    }

    private LeaderboardItemResponse toItem(WodCompletado wc, Integer posicion) {
        return LeaderboardItemResponse.builder()
            .posicion(posicion)
            .nombre(wc.getUsuario().getNombre())
            .escala(wc.getEscala())
            .duracionSegundos(wc.getDuracionSegundos())
            .estado(wc.getEstado() != null ? wc.getEstado() : EstadoEjecucion.COMPLETADO)
            .completadoEn(wc.getCompletadoEn())
            .nota(wc.getNota())
            .build();
    }
}
