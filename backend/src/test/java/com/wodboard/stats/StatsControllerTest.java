package com.wodboard.stats;

import com.wodboard.config.JwtAuthenticationFilter;
import com.wodboard.entity.Usuario;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    value = StatsController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
)
@Import(GlobalExceptionHandler.class)
class StatsControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {}

    @Autowired private MockMvc mockMvc;
    @MockBean private StatsService statsService;

    private static final Usuario COACH = Usuario.builder()
        .id(1L).nombre("Carlos").email("coach@box.com").passwordHash("h").rol(Rol.COACH).build();

    private static final Usuario ATLETA = Usuario.builder()
        .id(2L).nombre("Ana").email("ana@box.com").passwordHash("h").rol(Rol.ATLETA).build();

    @Test
    void resumen_coach_retorna_200() throws Exception {
        StatsResponse stats = StatsResponse.builder()
            .totalWodsCreados(7).totalCompletados(8)
            .tasaParticipacionPromedio(75.0).atletaMasActivo("Ana").wodMasPopular("Grace").build();
        when(statsService.obtenerResumen()).thenReturn(stats);

        mockMvc.perform(get("/api/stats/resumen").with(user(COACH)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalWodsCreados").value(7))
            .andExpect(jsonPath("$.atletaMasActivo").value("Ana"));
    }

    @Test
    void resumen_atleta_retorna_403() throws Exception {
        mockMvc.perform(get("/api/stats/resumen").with(user(ATLETA)))
            .andExpect(status().isForbidden());
    }
}
