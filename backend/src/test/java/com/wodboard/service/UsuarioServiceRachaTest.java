package com.wodboard.service;

import com.wodboard.entity.Usuario;
import com.wodboard.entity.Wod;
import com.wodboard.entity.WodCompletado;
import com.wodboard.enums.Escala;
import com.wodboard.enums.Rol;
import com.wodboard.enums.TipoWod;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.usuario.RachaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceRachaTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private WodCompletadoRepository wodCompletadoRepository;
    @InjectMocks private UsuarioService usuarioService;

    private static final Long USUARIO_ID = 1L;
    private static final LocalDate HOY = LocalDate.now();

    private WodCompletado completado(LocalDate fecha) {
        Wod wod = Wod.builder().id(1L).nombre("Grace").descripcion("30 C&J")
            .diaSemana("Lunes").fecha(fecha).tipo(TipoWod.FOR_TIME).build();
        Usuario usuario = Usuario.builder().id(USUARIO_ID).nombre("Ana").email("ana@box.com")
            .passwordHash("h").rol(Rol.ATLETA).build();
        return WodCompletado.builder().wod(wod).usuario(usuario)
            .completadoEn(fecha.atTime(9, 0)).escala(Escala.RX).build();
    }

    @Test
    void racha_cero_si_sin_completados() {
        when(wodCompletadoRepository.findByUsuarioIdOrderByCompletadoEnDesc(USUARIO_ID))
            .thenReturn(List.of());

        RachaResponse result = usuarioService.calcularRacha(USUARIO_ID);

        assertThat(result.getRachaActual()).isZero();
        assertThat(result.getRachaMaxima()).isZero();
        assertThat(result.getFechaInicioRachaActual()).isNull();
    }

    @Test
    void racha_cero_si_no_completo_hoy() {
        when(wodCompletadoRepository.findByUsuarioIdOrderByCompletadoEnDesc(USUARIO_ID))
            .thenReturn(List.of(completado(HOY.minusDays(1)), completado(HOY.minusDays(2))));

        RachaResponse result = usuarioService.calcularRacha(USUARIO_ID);

        assertThat(result.getRachaActual()).isZero();
        assertThat(result.getRachaMaxima()).isEqualTo(2);
    }

    @Test
    void racha_3_si_completo_3_dias_consecutivos_incluyendo_hoy() {
        when(wodCompletadoRepository.findByUsuarioIdOrderByCompletadoEnDesc(USUARIO_ID))
            .thenReturn(List.of(
                completado(HOY),
                completado(HOY.minusDays(1)),
                completado(HOY.minusDays(2))
            ));

        RachaResponse result = usuarioService.calcularRacha(USUARIO_ID);

        assertThat(result.getRachaActual()).isEqualTo(3);
        assertThat(result.getRachaMaxima()).isEqualTo(3);
        assertThat(result.getFechaInicioRachaActual()).isEqualTo(HOY.minusDays(2));
    }

    @Test
    void racha_maxima_mayor_que_racha_actual_cuando_hubo_mejor_racha_en_el_pasado() {
        // Racha de 4 hace tiempo, racha actual de 2
        when(wodCompletadoRepository.findByUsuarioIdOrderByCompletadoEnDesc(USUARIO_ID))
            .thenReturn(List.of(
                completado(HOY),
                completado(HOY.minusDays(1)),
                // gap aqui
                completado(HOY.minusDays(10)),
                completado(HOY.minusDays(11)),
                completado(HOY.minusDays(12)),
                completado(HOY.minusDays(13))
            ));

        RachaResponse result = usuarioService.calcularRacha(USUARIO_ID);

        assertThat(result.getRachaActual()).isEqualTo(2);
        assertThat(result.getRachaMaxima()).isEqualTo(4);
    }
}
