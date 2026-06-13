package com.wodboard.leaderboard;

import com.wodboard.config.JwtAuthenticationFilter;
import com.wodboard.entity.Usuario;
import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import com.wodboard.enums.Rol;
import com.wodboard.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    value = LeaderboardController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
)
@Import(GlobalExceptionHandler.class)
class LeaderboardControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {}

    @Autowired private MockMvc mockMvc;
    @MockBean private LeaderboardService leaderboardService;

    private static final Usuario ATLETA = Usuario.builder()
        .id(2L).nombre("Ana").email("ana@box.com").passwordHash("h").rol(Rol.ATLETA).build();

    private static final Usuario COACH = Usuario.builder()
        .id(1L).nombre("Carlos").email("coach@box.com").passwordHash("h").rol(Rol.COACH).build();

    // ── GET /diario ───────────────────────────────────────────────────────────

    @Test
    void diario_atleta_autenticado_retorna_200() throws Exception {
        LeaderboardItemResponse item = LeaderboardItemResponse.builder()
            .posicion(1).nombre("Ana").escala(Escala.RX)
            .duracionSegundos(180).estado(EstadoEjecucion.COMPLETADO)
            .completadoEn(LocalDateTime.now()).build();
        when(leaderboardService.obtenerDiario(any(LocalDate.class), any())).thenReturn(List.of(item));

        mockMvc.perform(get("/api/leaderboard/diario").with(user(ATLETA)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].posicion").value(1))
            .andExpect(jsonPath("$[0].nombre").value("Ana"))
            .andExpect(jsonPath("$[0].duracionSegundos").value(180));
    }

    @Test
    void diario_coach_autenticado_retorna_200() throws Exception {
        when(leaderboardService.obtenerDiario(any(LocalDate.class), any())).thenReturn(List.of());

        mockMvc.perform(get("/api/leaderboard/diario").with(user(COACH)))
            .andExpect(status().isOk());
    }

    @Test
    void diario_no_autenticado_retorna_401_o_403() throws Exception {
        mockMvc.perform(get("/api/leaderboard/diario"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status == 401 || status == 403 : "Se esperaba 401 o 403, got " + status;
            });
    }

    @Test
    void diario_con_parametros_fecha_y_escala() throws Exception {
        when(leaderboardService.obtenerDiario(any(LocalDate.class), any())).thenReturn(List.of());

        mockMvc.perform(get("/api/leaderboard/diario")
                .with(user(ATLETA))
                .param("fecha", "2025-01-15")
                .param("escala", "RX"))
            .andExpect(status().isOk());
    }

    // ── GET /mensual ──────────────────────────────────────────────────────────

    @Test
    void mensual_atleta_autenticado_retorna_200() throws Exception {
        RankingMensualItemResponse item = RankingMensualItemResponse.builder()
            .posicion(1).nombre("Ana").escala(Escala.RX)
            .puntos(18).wodsCompletados(2).promedioDuracionSegundos(180.0).build();
        when(leaderboardService.obtenerMensual(anyInt(), anyInt(), any())).thenReturn(List.of(item));

        mockMvc.perform(get("/api/leaderboard/mensual").with(user(ATLETA)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].puntos").value(18))
            .andExpect(jsonPath("$[0].wodsCompletados").value(2));
    }

    @Test
    void mensual_con_parametros_anio_mes_escala() throws Exception {
        when(leaderboardService.obtenerMensual(anyInt(), anyInt(), any())).thenReturn(List.of());

        mockMvc.perform(get("/api/leaderboard/mensual")
                .with(user(COACH))
                .param("anio", "2025")
                .param("mes", "6")
                .param("escala", "SCALED"))
            .andExpect(status().isOk());
    }
}
