package com.wodboard.wod;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wodboard.config.JwtAuthenticationFilter;
import com.wodboard.entity.Usuario;
import com.wodboard.enums.Escala;
import com.wodboard.enums.Rol;
import com.wodboard.enums.TipoWod;
import com.wodboard.exception.GlobalExceptionHandler;
import com.wodboard.exception.WodYaCompletadoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    value = WodController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
)
@Import(GlobalExceptionHandler.class)
class WodControllerPizarraTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {}

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private WodService wodService;

    private static final LocalDate HOY = LocalDate.now();

    private static final Usuario ATLETA = Usuario.builder()
        .id(2L).nombre("Ana").email("ana@box.com").passwordHash("h").rol(Rol.ATLETA).build();

    private static final Usuario COACH = Usuario.builder()
        .id(1L).nombre("Carlos").email("coach@box.com").passwordHash("h").rol(Rol.COACH).build();

    // ── GET /hoy ─────────────────────────────────────────────────────────────

    @Test
    void get_hoy_retorna_200_con_wod() throws Exception {
        WodHoyResponse hoy = WodHoyResponse.builder()
            .id(1L).nombre("Grace").descripcion("30 C&J").diaSemana("Lunes")
            .fecha(HOY).tipo(TipoWod.FOR_TIME).completadoPorMi(false).build();
        when(wodService.obtenerWodHoy(2L)).thenReturn(Optional.of(hoy));

        mockMvc.perform(get("/api/wods/hoy").with(user(ATLETA)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Grace"))
            .andExpect(jsonPath("$.completadoPorMi").value(false));
    }

    @Test
    void get_hoy_retorna_204_si_no_hay_wod() throws Exception {
        when(wodService.obtenerWodHoy(2L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/wods/hoy").with(user(ATLETA)))
            .andExpect(status().isNoContent());
    }

    // ── POST /completar ───────────────────────────────────────────────────────

    @Test
    void post_completar_atleta_retorna_201() throws Exception {
        CompletarRequest req = CompletarRequest.builder().escala(Escala.RX).nota("Bien!").build();
        WodCompletadoResponse resp = WodCompletadoResponse.builder()
            .id(99L).wodId(1L).usuarioId(2L)
            .completadoEn(LocalDateTime.now()).escala(Escala.RX).nota("Bien!").build();
        when(wodService.completar(eq(1L), eq(2L), any())).thenReturn(resp);

        mockMvc.perform(post("/api/wods/1/completar").with(user(ATLETA)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.escala").value("RX"));
    }

    @Test
    void post_completar_coach_retorna_403() throws Exception {
        CompletarRequest req = CompletarRequest.builder().escala(Escala.RX).build();

        mockMvc.perform(post("/api/wods/1/completar").with(user(COACH)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isForbidden());
    }

    @Test
    void post_completar_ya_completado_retorna_409() throws Exception {
        when(wodService.completar(eq(1L), eq(2L), any()))
            .thenThrow(new WodYaCompletadoException(1L));

        CompletarRequest req = CompletarRequest.builder().escala(Escala.RX).build();
        mockMvc.perform(post("/api/wods/1/completar").with(user(ATLETA)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isConflict());
    }

    // ── POST /resetear ────────────────────────────────────────────────────────

    @Test
    void post_resetear_atleta_retorna_204() throws Exception {
        doNothing().when(wodService).resetear(1L, 2L);

        mockMvc.perform(post("/api/wods/1/resetear").with(user(ATLETA)).with(csrf()))
            .andExpect(status().isNoContent());

        verify(wodService).resetear(1L, 2L);
    }

    @Test
    void post_resetear_coach_retorna_403() throws Exception {
        mockMvc.perform(post("/api/wods/1/resetear").with(user(COACH)).with(csrf()))
            .andExpect(status().isForbidden());
    }

    // ── GET /semana ───────────────────────────────────────────────────────────

    @Test
    @WithMockUser
    void get_semana_retorna_lista_de_7_items() throws Exception {
        WodSummaryResponse summary = new WodSummaryResponse(1L, "Grace", "Lunes", HOY, TipoWod.FOR_TIME, List.of());
        List<SemanaItemResponse> semana = List.of(
            new SemanaItemResponse(HOY, "Lunes", summary),
            new SemanaItemResponse(HOY.plusDays(1), "Martes", null)
        );
        when(wodService.obtenerSemana(any())).thenReturn(semana);

        mockMvc.perform(get("/api/wods/semana"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].wod.nombre").value("Grace"))
            .andExpect(jsonPath("$[1].wod").isEmpty());
    }

    // ── GET /asistencia ───────────────────────────────────────────────────────

    @Test
    void get_asistencia_coach_retorna_200() throws Exception {
        AsistenciaItemResponse item = new AsistenciaItemResponse("Ana", "ana@box.com",
            LocalDateTime.now(), Escala.RX);
        when(wodService.obtenerAsistencia(1L)).thenReturn(List.of(item));

        mockMvc.perform(get("/api/wods/1/asistencia").with(user(COACH)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].email").value("ana@box.com"));
    }

    @Test
    void get_asistencia_atleta_retorna_403() throws Exception {
        mockMvc.perform(get("/api/wods/1/asistencia").with(user(ATLETA)))
            .andExpect(status().isForbidden());
    }
}
