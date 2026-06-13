package com.wodboard.leaderboard;

import com.wodboard.entity.Usuario;
import com.wodboard.entity.Wod;
import com.wodboard.entity.WodCompletado;
import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import com.wodboard.enums.Rol;
import com.wodboard.enums.TipoWod;
import com.wodboard.repository.WodCompletadoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaderboardServiceTest {

    @Mock private WodCompletadoRepository wodCompletadoRepository;
    @InjectMocks private LeaderboardService leaderboardService;

    private static final LocalDate HOY = LocalDate.now();

    private Wod wod(LocalDate fecha) {
        return Wod.builder().id(1L).nombre("Grace").descripcion("30 C&J")
            .diaSemana("Lunes").fecha(fecha).tipo(TipoWod.FOR_TIME).build();
    }

    private Usuario atleta(Long id, String nombre) {
        return Usuario.builder().id(id).nombre(nombre).email(nombre + "@box.com")
            .passwordHash("h").rol(Rol.ATLETA).build();
    }

    private WodCompletado registro(Usuario u, Wod w, Escala escala, Integer duracion, EstadoEjecucion estado) {
        return WodCompletado.builder()
            .id(u.getId()).wod(w).usuario(u)
            .completadoEn(LocalDateTime.now())
            .escala(escala).duracionSegundos(duracion).estado(estado)
            .build();
    }

    // ── obtenerDiario ─────────────────────────────────────────────────────────

    @Test
    void diario_retorna_lista_vacia_sin_datos() {
        when(wodCompletadoRepository.findByWodFecha(HOY)).thenReturn(List.of());

        assertThat(leaderboardService.obtenerDiario(HOY, null)).isEmpty();
    }

    @Test
    void diario_ordena_completados_por_duracion_asc() {
        Wod w = wod(HOY);
        Usuario ana = atleta(1L, "Ana");
        Usuario beto = atleta(2L, "Beto");

        WodCompletado masLento = registro(ana, w, Escala.RX, 300, EstadoEjecucion.COMPLETADO);
        WodCompletado masRapido = registro(beto, w, Escala.RX, 200, EstadoEjecucion.COMPLETADO);

        when(wodCompletadoRepository.findByWodFecha(HOY)).thenReturn(List.of(masLento, masRapido));

        List<LeaderboardItemResponse> result = leaderboardService.obtenerDiario(HOY, null);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getNombre()).isEqualTo("Beto");
        assertThat(result.get(0).getPosicion()).isEqualTo(1);
        assertThat(result.get(1).getNombre()).isEqualTo("Ana");
        assertThat(result.get(1).getPosicion()).isEqualTo(2);
    }

    @Test
    void diario_ubica_abandonados_al_fondo_sin_posicion() {
        Wod w = wod(HOY);
        Usuario ana = atleta(1L, "Ana");
        Usuario beto = atleta(2L, "Beto");

        WodCompletado completado = registro(ana, w, Escala.RX, 200, EstadoEjecucion.COMPLETADO);
        WodCompletado abandonado = registro(beto, w, Escala.RX, 50, EstadoEjecucion.ABANDONADO);

        when(wodCompletadoRepository.findByWodFecha(HOY)).thenReturn(List.of(completado, abandonado));

        List<LeaderboardItemResponse> result = leaderboardService.obtenerDiario(HOY, null);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getNombre()).isEqualTo("Ana");
        assertThat(result.get(0).getPosicion()).isEqualTo(1);
        assertThat(result.get(1).getNombre()).isEqualTo("Beto");
        assertThat(result.get(1).getPosicion()).isNull();
        assertThat(result.get(1).getEstado()).isEqualTo(EstadoEjecucion.ABANDONADO);
    }

    @Test
    void diario_filtra_por_escala() {
        Wod w = wod(HOY);
        Usuario ana = atleta(1L, "Ana");
        Usuario beto = atleta(2L, "Beto");

        WodCompletado rx = registro(ana, w, Escala.RX, 200, EstadoEjecucion.COMPLETADO);
        WodCompletado scaled = registro(beto, w, Escala.SCALED, 150, EstadoEjecucion.COMPLETADO);

        when(wodCompletadoRepository.findByWodFecha(HOY)).thenReturn(List.of(rx, scaled));

        List<LeaderboardItemResponse> result = leaderboardService.obtenerDiario(HOY, Escala.RX);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNombre()).isEqualTo("Ana");
    }

    @Test
    void diario_trata_null_como_completado_para_registros_viejos() {
        Wod w = wod(HOY);
        WodCompletado viejo = registro(atleta(1L, "Ana"), w, Escala.RX, 300, null);

        when(wodCompletadoRepository.findByWodFecha(HOY)).thenReturn(List.of(viejo));

        List<LeaderboardItemResponse> result = leaderboardService.obtenerDiario(HOY, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPosicion()).isEqualTo(1);
        assertThat(result.get(0).getEstado()).isEqualTo(EstadoEjecucion.COMPLETADO);
    }

    // ── obtenerMensual ────────────────────────────────────────────────────────

    @Test
    void mensual_retorna_lista_vacia_sin_datos() {
        when(wodCompletadoRepository.findCompletadosEntreFechas(
            LocalDate.of(HOY.getYear(), HOY.getMonth(), 1),
            LocalDate.of(HOY.getYear(), HOY.getMonth(), HOY.lengthOfMonth())))
            .thenReturn(List.of());

        assertThat(leaderboardService.obtenerMensual(HOY.getYear(), HOY.getMonthValue(), null)).isEmpty();
    }

    @Test
    void mensual_primer_puesto_obtiene_10_puntos() {
        Wod w = wod(HOY);
        Usuario ana = atleta(1L, "Ana");
        WodCompletado c = registro(ana, w, Escala.RX, 200, EstadoEjecucion.COMPLETADO);

        LocalDate ini = LocalDate.of(HOY.getYear(), HOY.getMonth(), 1);
        LocalDate fin = ini.withDayOfMonth(ini.lengthOfMonth());
        when(wodCompletadoRepository.findCompletadosEntreFechas(ini, fin)).thenReturn(List.of(c));

        List<RankingMensualItemResponse> result = leaderboardService.obtenerMensual(HOY.getYear(), HOY.getMonthValue(), null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNombre()).isEqualTo("Ana");
        assertThat(result.get(0).getPuntos()).isEqualTo(10);
        assertThat(result.get(0).getPosicion()).isEqualTo(1);
        assertThat(result.get(0).getWodsCompletados()).isEqualTo(1);
    }

    @Test
    void mensual_acumula_puntos_de_multiples_wods() {
        LocalDate dia1 = HOY.withDayOfMonth(1);
        LocalDate dia2 = HOY.withDayOfMonth(2);
        Wod w1 = Wod.builder().id(1L).nombre("Grace").descripcion("d").diaSemana("L").fecha(dia1).tipo(TipoWod.FOR_TIME).build();
        Wod w2 = Wod.builder().id(2L).nombre("Fran").descripcion("d").diaSemana("M").fecha(dia2).tipo(TipoWod.FOR_TIME).build();

        Usuario ana = atleta(1L, "Ana");
        Usuario beto = atleta(2L, "Beto");

        // Dia 1: Ana 1°, Beto 2°
        WodCompletado c1a = registro(ana, w1, Escala.RX, 180, EstadoEjecucion.COMPLETADO);
        WodCompletado c1b = registro(beto, w1, Escala.RX, 200, EstadoEjecucion.COMPLETADO);
        // Dia 2: Beto 1°, Ana 2°
        WodCompletado c2b = registro(beto, w2, Escala.RX, 160, EstadoEjecucion.COMPLETADO);
        WodCompletado c2a = registro(ana, w2, Escala.RX, 190, EstadoEjecucion.COMPLETADO);

        LocalDate ini = LocalDate.of(HOY.getYear(), HOY.getMonth(), 1);
        LocalDate fin = ini.withDayOfMonth(ini.lengthOfMonth());
        when(wodCompletadoRepository.findCompletadosEntreFechas(ini, fin))
            .thenReturn(List.of(c1a, c1b, c2b, c2a));

        List<RankingMensualItemResponse> result = leaderboardService.obtenerMensual(HOY.getYear(), HOY.getMonthValue(), null);

        // Ana: 10 (1°) + 8 (2°) = 18
        // Beto: 8 (2°) + 10 (1°) = 18  → empate, orden puede variar, ambos tienen 18
        assertThat(result).hasSize(2);
        assertThat(result.stream().mapToInt(RankingMensualItemResponse::getPuntos).sum()).isEqualTo(36);
        assertThat(result.get(0).getWodsCompletados()).isEqualTo(2);
    }

    @Test
    void mensual_ordena_por_puntos_descendente() {
        Wod w = wod(HOY.withDayOfMonth(1));
        Usuario ana = atleta(1L, "Ana");
        Usuario beto = atleta(2L, "Beto");
        Usuario carlos = atleta(3L, "Carlos");

        WodCompletado c1 = registro(ana, w, Escala.RX, 100, EstadoEjecucion.COMPLETADO);   // 1° = 10 pts
        WodCompletado c2 = registro(beto, w, Escala.RX, 200, EstadoEjecucion.COMPLETADO);  // 2° = 8 pts
        WodCompletado c3 = registro(carlos, w, Escala.RX, 300, EstadoEjecucion.COMPLETADO); // 3° = 6 pts

        LocalDate ini = LocalDate.of(HOY.getYear(), HOY.getMonth(), 1);
        LocalDate fin = ini.withDayOfMonth(ini.lengthOfMonth());
        when(wodCompletadoRepository.findCompletadosEntreFechas(ini, fin)).thenReturn(List.of(c1, c2, c3));

        List<RankingMensualItemResponse> result = leaderboardService.obtenerMensual(HOY.getYear(), HOY.getMonthValue(), null);

        assertThat(result.get(0).getPuntos()).isEqualTo(10);
        assertThat(result.get(1).getPuntos()).isEqualTo(8);
        assertThat(result.get(2).getPuntos()).isEqualTo(6);
        assertThat(result.get(0).getPosicion()).isEqualTo(1);
        assertThat(result.get(2).getPosicion()).isEqualTo(3);
    }
}
