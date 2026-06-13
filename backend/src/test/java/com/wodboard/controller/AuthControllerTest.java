package com.wodboard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wodboard.config.JwtAuthenticationFilter;
import com.wodboard.dto.request.LoginRequest;
import com.wodboard.dto.request.RegistroRequest;
import com.wodboard.dto.response.AuthResponse;
import com.wodboard.dto.response.UsuarioResponse;
import com.wodboard.enums.Rol;
import com.wodboard.exception.EmailDuplicadoException;
import com.wodboard.exception.GlobalExceptionHandler;
import com.wodboard.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    value = AuthController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class},
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private UsuarioService usuarioService;

    private static final UsuarioResponse USUARIO_RESPONSE =
        new UsuarioResponse(1L, "Ana Atleta", "ana@box.com", Rol.ATLETA);
    private static final AuthResponse AUTH_RESPONSE =
        new AuthResponse("jwt.token.here", USUARIO_RESPONSE);

    @Test
    void registro_exitoso_devuelve_201_con_token() throws Exception {
        RegistroRequest request = new RegistroRequest("Ana Atleta", "ana@box.com", "pass1234", Rol.ATLETA);
        when(usuarioService.registrar(any())).thenReturn(AUTH_RESPONSE);

        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").value("jwt.token.here"))
            .andExpect(jsonPath("$.usuario.email").value("ana@box.com"));
    }

    @Test
    void registro_email_duplicado_devuelve_409() throws Exception {
        RegistroRequest request = new RegistroRequest("Ana", "dup@box.com", "pass1234", Rol.ATLETA);
        when(usuarioService.registrar(any())).thenThrow(new EmailDuplicadoException("dup@box.com"));

        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isConflict());
    }

    @Test
    void registro_email_invalido_devuelve_400() throws Exception {
        // email vacío — falla validación @Email @NotBlank
        RegistroRequest request = new RegistroRequest("Ana", "", "pass1234", Rol.ATLETA);

        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void login_exitoso_devuelve_200_con_token() throws Exception {
        LoginRequest request = new LoginRequest("ana@box.com", "pass1234");
        when(usuarioService.autenticar(any())).thenReturn(AUTH_RESPONSE);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("jwt.token.here"))
            .andExpect(jsonPath("$.usuario.rol").value("ATLETA"));
    }

    @Test
    void login_credenciales_invalidas_devuelve_401() throws Exception {
        LoginRequest request = new LoginRequest("ana@box.com", "wrong");
        when(usuarioService.autenticar(any())).thenThrow(new BadCredentialsException("bad"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnauthorized());
    }
}
