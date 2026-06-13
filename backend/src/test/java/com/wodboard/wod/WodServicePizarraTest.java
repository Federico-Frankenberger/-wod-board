package com.wodboard.wod;

import com.wodboard.entity.Usuario;
import com.wodboard.entity.Wod;
import com.wodboard.entity.WodCompletado;
import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import com.wodboard.enums.Rol;
import com.wodboard.enums.TipoWod;
import com.wodboard.exception.WodNoEsDeHoyException;
import com.wodboard.exception.WodNotFoundException;
import com.wodboard.exception.WodYaCompletadoException;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.repository.WodRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WodServicePizarraTest {

    @Mock private WodRepository wodRepository;
    @Mock private WodCompletadoRepository wodCompletadoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private WodService wodService;

    private static final LocalDate HOY = LocalDate.now();
    private static final Long USUARIO_ID = 1L;

    private Wod wodDeHoy() {
        return Wod.builder().id(10L).nombre("Grace").descripcion("30 C&J").diaSemana("Lunes")
            .fecha(HOY).tipo(TipoWod.FOR_TIME).build();
    }

    private Usuario atletaBase() {
        return Usuario.builder().id(USUARIO_ID).nombre("Ana").email("ana@box.com")
            .passwordHash("h").rol(Rol.ATLETA).build();
    }

    // ── obtenerWodHoy ────────────────────────────────────────────────────────

    @Test
    void obtenerWodHoy_retorna_empty_si_no_hay_wod() {
        when(wodRepository.findFirstByFechaOrderByIdDesc(HOY)).thenReturn(Optional.empty());

        assertThat(wodService.obtenerWodHoy(USUARIO_ID)).isEmpty();
    }

    @Test
    void obtenerWodHoy_retorna_completadoPorMi_false_si_no_completo() {
        when(wodRepository.findFirstByFechaOrderByIdDesc(HOY)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.findByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(Optional.empty());

        WodHoyResponse result = wodService.obtenerWodHoy(USUARIO_ID).orElseThrow();

        assertThat(result.isCompletadoPorMi()).isFalse();
        assertThat(result.getEstadoMiEjecucion()).isNull();
        assertThat(result.getDuracionMiEjecucion()).isNull();
        assertThat(result.getNombre()).isEqualTo("Grace");
    }

    @Test
    void obtenerWodHoy_retorna_estado_y_duracion_cuando_hay_registro() {
        WodCompletado completado = WodCompletado.builder()
            .id(1L).wod(wodDeHoy()).usuario(atletaBase())
            .completadoEn(LocalDateTime.now()).escala(Escala.RX)
            .estado(EstadoEjecucion.COMPLETADO).duracionSegundos(300)
            .build();
        when(wodRepository.findFirstByFechaOrderByIdDesc(HOY)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.findByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(Optional.of(completado));

        WodHoyResponse result = wodService.obtenerWodHoy(USUARIO_ID).orElseThrow();

        assertThat(result.isCompletadoPorMi()).isTrue();
        assertThat(result.getEstadoMiEjecucion()).isEqualTo(EstadoEjecucion.COMPLETADO);
        assertThat(result.getDuracionMiEjecucion()).isEqualTo(300);
    }

    @Test
    void obtenerWodHoy_retorna_estado_abandonado_cuando_corresponde() {
        WodCompletado abandonado = WodCompletado.builder()
            .id(2L).wod(wodDeHoy()).usuario(atletaBase())
            .completadoEn(LocalDateTime.now()).escala(Escala.SCALED)
            .estado(EstadoEjecucion.ABANDONADO).duracionSegundos(120)
            .build();
        when(wodRepository.findFirstByFechaOrderByIdDesc(HOY)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.findByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(Optional.of(abandonado));

        WodHoyResponse result = wodService.obtenerWodHoy(USUARIO_ID).orElseThrow();

        assertThat(result.isCompletadoPorMi()).isTrue();
        assertThat(result.getEstadoMiEjecucion()).isEqualTo(EstadoEjecucion.ABANDONADO);
    }

    // ── completar ────────────────────────────────────────────────────────────

    @Test
    void completar_lanza_WodNoEsDeHoyException_si_fecha_diferente() {
        Wod wodAyer = Wod.builder().id(5L).nombre("Fran").descripcion("...")
            .diaSemana("Dom").fecha(HOY.minusDays(1)).tipo(TipoWod.FOR_TIME).build();
        when(wodRepository.findById(5L)).thenReturn(Optional.of(wodAyer));

        CompletarRequest req = CompletarRequest.builder().escala(Escala.RX).build();
        assertThatThrownBy(() -> wodService.completar(5L, USUARIO_ID, req))
            .isInstanceOf(WodNoEsDeHoyException.class);
    }

    @Test
    void completar_lanza_WodYaCompletadoException_si_ya_completo() {
        when(wodRepository.findById(10L)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.existsByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(true);

        CompletarRequest req = CompletarRequest.builder().escala(Escala.RX).build();
        assertThatThrownBy(() -> wodService.completar(10L, USUARIO_ID, req))
            .isInstanceOf(WodYaCompletadoException.class);
    }

    @Test
    void completar_guarda_duracion_y_estado_cuando_se_proporcionan() {
        when(wodRepository.findById(10L)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.existsByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(false);
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(atletaBase()));

        WodCompletado savedCompletado = WodCompletado.builder().id(99L).wod(wodDeHoy()).usuario(atletaBase())
            .completadoEn(LocalDateTime.now()).escala(Escala.RX).nota("Bien!")
            .duracionSegundos(250).estado(EstadoEjecucion.COMPLETADO).build();
        when(wodCompletadoRepository.save(any())).thenReturn(savedCompletado);

        CompletarRequest req = CompletarRequest.builder()
            .escala(Escala.RX).nota("Bien!").duracionSegundos(250).build();
        WodCompletadoResponse result = wodService.completar(10L, USUARIO_ID, req);

        assertThat(result.getId()).isEqualTo(99L);
        assertThat(result.getEscala()).isEqualTo(Escala.RX);
        assertThat(result.getDuracionSegundos()).isEqualTo(250);
        assertThat(result.getEstado()).isEqualTo(EstadoEjecucion.COMPLETADO);
    }

    @Test
    void completar_usa_COMPLETADO_como_default_si_estado_no_se_provee() {
        when(wodRepository.findById(10L)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.existsByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(false);
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(atletaBase()));
        when(wodCompletadoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CompletarRequest req = CompletarRequest.builder().escala(Escala.RX).build();
        wodService.completar(10L, USUARIO_ID, req);

        verify(wodCompletadoRepository).save(argThat(wc -> wc.getEstado() == EstadoEjecucion.COMPLETADO));
    }

    @Test
    void completar_guarda_ABANDONADO_cuando_se_indica() {
        when(wodRepository.findById(10L)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.existsByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(false);
        when(usuarioRepository.findById(USUARIO_ID)).thenReturn(Optional.of(atletaBase()));
        when(wodCompletadoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CompletarRequest req = CompletarRequest.builder()
            .escala(Escala.SCALED).estado(EstadoEjecucion.ABANDONADO).duracionSegundos(60).build();
        wodService.completar(10L, USUARIO_ID, req);

        verify(wodCompletadoRepository).save(argThat(wc ->
            wc.getEstado() == EstadoEjecucion.ABANDONADO && wc.getDuracionSegundos() == 60));
    }

    @Test
    void completar_lanza_WodNotFoundException_si_wod_no_existe() {
        when(wodRepository.findById(999L)).thenReturn(Optional.empty());

        CompletarRequest req = CompletarRequest.builder().escala(Escala.RX).build();
        assertThatThrownBy(() -> wodService.completar(999L, USUARIO_ID, req))
            .isInstanceOf(WodNotFoundException.class);
    }

    // ── resetear ─────────────────────────────────────────────────────────────

    @Test
    void resetear_lanza_WodNotFoundException_si_wod_no_existe() {
        when(wodRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> wodService.resetear(999L, USUARIO_ID))
            .isInstanceOf(WodNotFoundException.class);
    }

    @Test
    void resetear_lanza_WodNoEsDeHoyException_si_fecha_diferente() {
        Wod wodAyer = Wod.builder().id(5L).nombre("Fran").descripcion("...")
            .diaSemana("Dom").fecha(HOY.minusDays(1)).tipo(TipoWod.FOR_TIME).build();
        when(wodRepository.findById(5L)).thenReturn(Optional.of(wodAyer));

        assertThatThrownBy(() -> wodService.resetear(5L, USUARIO_ID))
            .isInstanceOf(WodNoEsDeHoyException.class);
    }

    @Test
    void resetear_elimina_registro_si_existe() {
        WodCompletado completado = WodCompletado.builder()
            .id(1L).wod(wodDeHoy()).usuario(atletaBase())
            .completadoEn(LocalDateTime.now()).escala(Escala.RX)
            .estado(EstadoEjecucion.COMPLETADO).build();
        when(wodRepository.findById(10L)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.findByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(Optional.of(completado));

        wodService.resetear(10L, USUARIO_ID);

        verify(wodCompletadoRepository).delete(completado);
    }

    @Test
    void resetear_no_hace_nada_si_no_hay_registro() {
        when(wodRepository.findById(10L)).thenReturn(Optional.of(wodDeHoy()));
        when(wodCompletadoRepository.findByWodIdAndUsuarioId(10L, USUARIO_ID)).thenReturn(Optional.empty());

        assertThatCode(() -> wodService.resetear(10L, USUARIO_ID)).doesNotThrowAnyException();
        verify(wodCompletadoRepository, never()).delete(any());
    }
}
