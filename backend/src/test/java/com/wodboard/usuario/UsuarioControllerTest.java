package com.wodboard.usuario;

import com.wodboard.config.JwtAuthenticationFilter;
import com.wodboard.entity.Usuario;
import com.wodboard.enums.Escala;
import com.wodboard.enums.Rol;
import com.wodboard.enums.TipoWod;
import com.wodboard.exception.GlobalExceptionHandler;
import com.wodboard.service.UsuarioService;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    value = UsuarioController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
)
@Import(GlobalExceptionHandler.class)
class UsuarioControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {}

    @Autowired private MockMvc mockMvc;
    @MockBean private UsuarioService usuarioService;

    private static final Usuario ATLETA = Usuario.builder()
        .id(2L).nombre("Ana").email("ana@box.com").passwordHash("h").rol(Rol.ATLETA).build();

    private static final Usuario COACH = Usuario.builder()
        .id(1L).nombre("Carlos").email("coach@box.com").passwordHash("h").rol(Rol.COACH).build();

    @Test
    void historial_atleta_retorna_200() throws Exception {
        HistorialItemResponse item = HistorialItemResponse.builder()
            .wodId(1L).nombreWod("Grace").tipoWod(TipoWod.FOR_TIME)
            .fechaWod(LocalDate.now()).completadoEn(LocalDateTime.now()).escala(Escala.RX).build();
        when(usuarioService.obtenerHistorial(2L)).thenReturn(List.of(item));

        mockMvc.perform(get("/api/usuarios/historial").with(user(ATLETA)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombreWod").value("Grace"));
    }

    @Test
    void racha_atleta_retorna_200() throws Exception {
        RachaResponse racha = RachaResponse.builder().rachaActual(3).rachaMaxima(6)
            .fechaInicioRachaActual(LocalDate.now().minusDays(2)).build();
        when(usuarioService.calcularRacha(2L)).thenReturn(racha);

        mockMvc.perform(get("/api/usuarios/racha").with(user(ATLETA)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rachaActual").value(3));
    }

    @Test
    void historial_coach_retorna_403() throws Exception {
        mockMvc.perform(get("/api/usuarios/historial").with(user(COACH)))
            .andExpect(status().isForbidden());
    }

    @Test
    void racha_coach_retorna_403() throws Exception {
        mockMvc.perform(get("/api/usuarios/racha").with(user(COACH)))
            .andExpect(status().isForbidden());
    }
}
