package com.wodboard.service;

import com.wodboard.entity.Usuario;
import com.wodboard.enums.Rol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    // 32 chars minimum for HS256
    private static final String SECRET = "test-secret-key-at-least-32-chars!!";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        ReflectionTestUtils.setField(jwtService, "expirationMs", 86400000L);
    }

    @Test
    void token_generado_es_valido_para_mismo_usuario() {
        Usuario usuario = Usuario.builder()
            .id(1L).nombre("Test").email("test@example.com")
            .passwordHash("hash").rol(Rol.ATLETA).build();

        String token = jwtService.generarToken(usuario);

        assertThat(jwtService.esValido(token, usuario)).isTrue();
    }

    @Test
    void extrae_email_correcto_del_token() {
        Usuario usuario = Usuario.builder()
            .id(2L).nombre("Coach").email("coach@box.com")
            .passwordHash("hash").rol(Rol.COACH).build();

        String token = jwtService.generarToken(usuario);

        assertThat(jwtService.extraerEmail(token)).isEqualTo("coach@box.com");
    }

    @Test
    void extrae_rol_correcto_del_token() {
        Usuario usuario = Usuario.builder()
            .id(3L).nombre("Ana").email("ana@box.com")
            .passwordHash("hash").rol(Rol.ATLETA).build();

        String token = jwtService.generarToken(usuario);

        assertThat(jwtService.extraerRol(token)).isEqualTo("ATLETA");
    }

    @Test
    void token_invalido_no_es_valido() {
        Usuario usuario = Usuario.builder()
            .id(4L).nombre("Ana").email("ana@box.com")
            .passwordHash("hash").rol(Rol.ATLETA).build();

        assertThat(jwtService.esValido("not.a.token", usuario)).isFalse();
    }

    @Test
    void token_de_usuario_diferente_no_es_valido() {
        Usuario usuarioA = Usuario.builder()
            .id(1L).nombre("A").email("a@box.com").passwordHash("h").rol(Rol.ATLETA).build();
        Usuario usuarioB = Usuario.builder()
            .id(2L).nombre("B").email("b@box.com").passwordHash("h").rol(Rol.ATLETA).build();

        String tokenA = jwtService.generarToken(usuarioA);

        assertThat(jwtService.esValido(tokenA, usuarioB)).isFalse();
    }
}
