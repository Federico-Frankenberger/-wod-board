package com.wodboard.stats;

import com.wodboard.entity.Wod;
import com.wodboard.enums.Escala;
import com.wodboard.enums.Rol;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.repository.WodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final WodRepository wodRepository;
    private final WodCompletadoRepository wodCompletadoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public StatsResponse obtenerResumen() {
        long totalWods = wodRepository.count();
        long totalCompletados = wodCompletadoRepository.count();
        long totalAtletas = usuarioRepository.countByRol(Rol.ATLETA);

        double tasaParticipacion = calcularTasaParticipacion(totalAtletas);

        String atletaMasActivo = wodCompletadoRepository.findUsuarioIdMasActivo()
            .flatMap(usuarioRepository::findById)
            .map(u -> u.getNombre())
            .orElse(null);

        String wodMasPopular = wodCompletadoRepository.findWodIdMasPopular()
            .flatMap(wodRepository::findById)
            .map(w -> w.getNombre())
            .orElse(null);

        return StatsResponse.builder()
            .totalWodsCreados(totalWods)
            .totalCompletados(totalCompletados)
            .tasaParticipacionPromedio(tasaParticipacion)
            .atletaMasActivo(atletaMasActivo)
            .wodMasPopular(wodMasPopular)
            .build();
    }

    @Transactional(readOnly = true)
    public List<WodStatsDetalleResponse> obtenerPorWod() {
        List<Wod> wods = wodRepository.findAllByOrderByFechaDesc();
        List<Object[]> counts = wodCompletadoRepository.countByWodAndEscala();

        Map<Long, Long> rxPorWod = new HashMap<>();
        Map<Long, Long> scaledPorWod = new HashMap<>();
        for (Object[] row : counts) {
            Long wodId = (Long) row[0];
            Escala escala = (Escala) row[1];
            Long count = (Long) row[2];
            if (escala == Escala.RX) rxPorWod.put(wodId, count);
            else scaledPorWod.put(wodId, count);
        }

        return wods.stream()
            .map(wod -> {
                long rx = rxPorWod.getOrDefault(wod.getId(), 0L);
                long scaled = scaledPorWod.getOrDefault(wod.getId(), 0L);
                return WodStatsDetalleResponse.builder()
                    .id(wod.getId())
                    .nombre(wod.getNombre())
                    .fecha(wod.getFecha())
                    .tipo(wod.getTipo())
                    .totalCompletados(rx + scaled)
                    .cantidadRX(rx)
                    .cantidadScaled(scaled)
                    .build();
            })
            .toList();
    }

    private double calcularTasaParticipacion(long totalAtletas) {
        if (totalAtletas == 0) {
            return 0.0;
        }
        List<Object[]> completadosPorWod = wodCompletadoRepository.countByWod();
        if (completadosPorWod.isEmpty()) {
            return 0.0;
        }
        double suma = completadosPorWod.stream()
            .mapToDouble(row -> ((Number) row[1]).doubleValue() * 100.0 / totalAtletas)
            .sum();
        return suma / completadosPorWod.size();
    }
}
