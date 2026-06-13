package com.wodboard.wod;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wodboard.config.JwtAuthenticationFilter;
import com.wodboard.enums.TipoWod;
import com.wodboard.wod.BloqueWodRequest;
import com.wodboard.wod.BloqueWodResponse;
import com.wodboard.exception.GlobalExceptionHandler;
import com.wodboard.exception.WodNotFoundException;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    value = WodController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
)
@Import(GlobalExceptionHandler.class)
class WodControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {}

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private WodService wodService;

    private static final LocalDate FECHA = LocalDate.of(2024, 6, 10);
    private static final WodRequest VALID_REQUEST = WodRequest.builder()
        .nombre("Grace").descripcion("30 Clean & Jerks").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME).build();
    private static final WodResponse WOD_RESPONSE = WodResponse.builder()
        .id(1L).nombre("Grace").descripcion("30 Clean & Jerks").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME).bloques(List.of()).build();

    @Test
    @WithMockUser(roles = "COACH")
    void post_con_coach_retorna_201() throws Exception {
        when(wodService.crear(any())).thenReturn(WOD_RESPONSE);

        mockMvc.perform(post("/api/wods").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(VALID_REQUEST)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nombre").value("Grace"));
    }

    @Test
    @WithMockUser(roles = "ATLETA")
    void post_con_atleta_retorna_403() throws Exception {
        mockMvc.perform(post("/api/wods").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(VALID_REQUEST)))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COACH")
    void put_wod_inexistente_retorna_404() throws Exception {
        when(wodService.actualizar(eq(99L), any())).thenThrow(new WodNotFoundException(99L));

        mockMvc.perform(put("/api/wods/99").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(VALID_REQUEST)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ATLETA")
    void put_con_atleta_retorna_403() throws Exception {
        mockMvc.perform(put("/api/wods/1").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(VALID_REQUEST)))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COACH")
    void delete_wod_existente_retorna_204() throws Exception {
        doNothing().when(wodService).eliminar(1L);

        mockMvc.perform(delete("/api/wods/1").with(csrf()))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ATLETA")
    void delete_con_atleta_retorna_403() throws Exception {
        mockMvc.perform(delete("/api/wods/1").with(csrf()))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void get_lista_retorna_200_con_summaries() throws Exception {
        WodSummaryResponse summary = new WodSummaryResponse(1L, "Grace", "Lunes", FECHA, TipoWod.FOR_TIME, List.of());
        when(wodService.listar()).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/wods"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").value("Grace"))
            .andExpect(jsonPath("$[0].descripcion").doesNotExist());
    }

    @Test
    @WithMockUser
    void get_detalle_retorna_200_con_descripcion() throws Exception {
        when(wodService.obtenerPorId(1L)).thenReturn(WOD_RESPONSE);

        mockMvc.perform(get("/api/wods/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.descripcion").value("30 Clean & Jerks"));
    }

    @Test
    @WithMockUser
    void get_detalle_wod_inexistente_retorna_404() throws Exception {
        when(wodService.obtenerPorId(99L)).thenThrow(new WodNotFoundException(99L));

        mockMvc.perform(get("/api/wods/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "COACH")
    void post_con_bloques_retorna_bloques_en_json() throws Exception {
        WodRequest reqConBloques = WodRequest.builder()
            .nombre("Grace").descripcion("Classic").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME)
            .bloques(List.of(BloqueWodRequest.builder().nombre("WOD").descripcion("21-15-9").build()))
            .build();
        WodResponse respConBloques = WodResponse.builder()
            .id(1L).nombre("Grace").descripcion("Classic").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME)
            .bloques(List.of(BloqueWodResponse.builder().id(1L).orden(1).nombre("WOD").descripcion("21-15-9").build()))
            .build();

        when(wodService.crear(any())).thenReturn(respConBloques);

        mockMvc.perform(post("/api/wods").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reqConBloques)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.bloques").isArray())
            .andExpect(jsonPath("$.bloques[0].nombre").value("WOD"))
            .andExpect(jsonPath("$.bloques[0].orden").value(1));
    }

    @Test
    @WithMockUser
    void get_detalle_incluye_bloques_en_json() throws Exception {
        WodResponse respConBloques = WodResponse.builder()
            .id(1L).nombre("Grace").descripcion("d").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME)
            .bloques(List.of(
                BloqueWodResponse.builder().id(1L).orden(1).nombre("Strength").descripcion("5x5").build(),
                BloqueWodResponse.builder().id(2L).orden(2).nombre("WOD").descripcion("21-15-9").build()
            ))
            .build();

        when(wodService.obtenerPorId(1L)).thenReturn(respConBloques);

        mockMvc.perform(get("/api/wods/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.bloques").isArray())
            .andExpect(jsonPath("$.bloques.length()").value(2))
            .andExpect(jsonPath("$.bloques[0].nombre").value("Strength"))
            .andExpect(jsonPath("$.bloques[1].nombre").value("WOD"));
    }
}
