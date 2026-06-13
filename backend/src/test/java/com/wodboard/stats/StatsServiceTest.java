package com.wodboard.stats;

import com.wodboard.enums.Rol;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.repository.WodRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock private WodRepository wodRepository;
    @Mock private WodCompletadoRepository wodCompletadoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private StatsService statsService;

    @Test
    void resumen_con_datos_vacios_retorna_null_en_atleta_y_wod() {
        when(wodRepository.count()).thenReturn(0L);
        when(wodCompletadoRepository.count()).thenReturn(0L);
        when(usuarioRepository.countByRol(Rol.ATLETA)).thenReturn(0L);
        when(wodCompletadoRepository.findUsuarioIdMasActivo()).thenReturn(Optional.empty());
        when(wodCompletadoRepository.findWodIdMasPopular()).thenReturn(Optional.empty());

        StatsResponse result = statsService.obtenerResumen();

        assertThat(result.getTotalWodsCreados()).isZero();
        assertThat(result.getTotalCompletados()).isZero();
        assertThat(result.getTasaParticipacionPromedio()).isZero();
        assertThat(result.getAtletaMasActivo()).isNull();
        assertThat(result.getWodMasPopular()).isNull();
    }

    @Test
    void resumen_retorna_totales_correctos() {
        when(wodRepository.count()).thenReturn(7L);
        when(wodCompletadoRepository.count()).thenReturn(8L);
        when(usuarioRepository.countByRol(Rol.ATLETA)).thenReturn(2L);
        when(wodCompletadoRepository.countByWod()).thenReturn(List.of());
        when(wodCompletadoRepository.findUsuarioIdMasActivo()).thenReturn(Optional.empty());
        when(wodCompletadoRepository.findWodIdMasPopular()).thenReturn(Optional.empty());

        StatsResponse result = statsService.obtenerResumen();

        assertThat(result.getTotalWodsCreados()).isEqualTo(7L);
        assertThat(result.getTotalCompletados()).isEqualTo(8L);
    }
}
