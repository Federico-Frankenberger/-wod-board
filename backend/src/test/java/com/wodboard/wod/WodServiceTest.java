package com.wodboard.wod;

import com.wodboard.entity.BloqueWod;
import com.wodboard.entity.Wod;
import com.wodboard.enums.TipoWod;
import com.wodboard.exception.WodNotFoundException;
import com.wodboard.repository.WodRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WodServiceTest {

    @Mock private WodRepository wodRepository;
    @InjectMocks private WodService wodService;

    private static final LocalDate FECHA = LocalDate.of(2024, 6, 10);
    private static final WodRequest REQUEST = WodRequest.builder()
        .nombre("Grace").descripcion("30 Clean & Jerks").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME).build();

    // ── crear ─────────────────────────────────────────────────────────────────

    @Test
    void crear_guarda_y_retorna_response_con_datos_correctos() {
        Wod saved = Wod.builder().id(1L).nombre("Grace").descripcion("30 Clean & Jerks")
            .diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME).build();
        when(wodRepository.save(any())).thenReturn(saved);

        WodResponse result = wodService.crear(REQUEST);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNombre()).isEqualTo("Grace");
        assertThat(result.getDescripcion()).isEqualTo("30 Clean & Jerks");
        verify(wodRepository).save(any(Wod.class));
    }

    @Test
    void crear_sin_bloques_retorna_lista_de_bloques_vacia() {
        Wod saved = Wod.builder().id(1L).nombre("Grace").descripcion("30 C&J")
            .diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME).build();
        when(wodRepository.save(any())).thenReturn(saved);

        WodResponse result = wodService.crear(REQUEST);

        assertThat(result.getBloques()).isEmpty();
    }

    @Test
    void crear_con_bloques_persiste_bloques_en_respuesta() {
        BloqueWodRequest bloqueReq = BloqueWodRequest.builder()
            .nombre("WOD").descripcion("21-15-9 Thrusters").build();
        WodRequest req = WodRequest.builder()
            .nombre("Grace").descripcion("Classic").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME)
            .bloques(List.of(bloqueReq))
            .build();

        when(wodRepository.save(any())).thenAnswer(inv -> {
            Wod wod = inv.getArgument(0);
            wod.setId(1L);
            return wod;
        });

        WodResponse result = wodService.crear(req);

        assertThat(result.getBloques()).hasSize(1);
        assertThat(result.getBloques().get(0).getNombre()).isEqualTo("WOD");
        assertThat(result.getBloques().get(0).getOrden()).isEqualTo(1);
        assertThat(result.getBloques().get(0).getDescripcion()).isEqualTo("21-15-9 Thrusters");
    }

    @Test
    void crear_con_multiples_bloques_asigna_orden_secuencial() {
        WodRequest req = WodRequest.builder()
            .nombre("X").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME)
            .bloques(List.of(
                BloqueWodRequest.builder().nombre("Warm Up").descripcion("5 min").build(),
                BloqueWodRequest.builder().nombre("Strength").descripcion("5x5 Squat").build(),
                BloqueWodRequest.builder().nombre("WOD").descripcion("21-15-9").build()
            ))
            .build();

        when(wodRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        WodResponse result = wodService.crear(req);

        assertThat(result.getBloques()).hasSize(3);
        assertThat(result.getBloques().get(0).getOrden()).isEqualTo(1);
        assertThat(result.getBloques().get(1).getOrden()).isEqualTo(2);
        assertThat(result.getBloques().get(2).getOrden()).isEqualTo(3);
    }

    // ── actualizar ────────────────────────────────────────────────────────────

    @Test
    void actualizar_lanza_WodNotFoundException_si_id_no_existe() {
        when(wodRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> wodService.actualizar(99L, REQUEST))
            .isInstanceOf(WodNotFoundException.class);
    }

    @Test
    void actualizar_reemplaza_todos_los_campos() {
        Wod existing = Wod.builder().id(1L).nombre("Old").descripcion("Old desc")
            .diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.AMRAP).build();
        when(wodRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(wodRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        WodRequest updateRequest = WodRequest.builder()
            .nombre("Grace").descripcion("30 C&J").diaSemana("Martes").fecha(FECHA).tipo(TipoWod.FOR_TIME).build();
        WodResponse result = wodService.actualizar(1L, updateRequest);

        assertThat(result.getNombre()).isEqualTo("Grace");
        assertThat(result.getDiaSemana()).isEqualTo("Martes");
    }

    @Test
    void actualizar_con_bloques_reemplaza_bloques_existentes() {
        Wod existing = Wod.builder().id(1L).nombre("Old").descripcion("d")
            .diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.AMRAP).build();
        BloqueWod bloqueViejo = BloqueWod.builder()
            .id(10L).wod(existing).orden(1).nombre("Warm Up").descripcion("Jump rope").build();
        existing.getBloques().add(bloqueViejo);

        when(wodRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(wodRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        WodRequest updateReq = WodRequest.builder()
            .nombre("New").descripcion("d").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME)
            .bloques(List.of(BloqueWodRequest.builder().nombre("WOD").descripcion("21-15-9").build()))
            .build();

        WodResponse result = wodService.actualizar(1L, updateReq);

        assertThat(result.getBloques()).hasSize(1);
        assertThat(result.getBloques().get(0).getNombre()).isEqualTo("WOD");
    }

    @Test
    void actualizar_con_lista_vacia_elimina_todos_los_bloques() {
        Wod existing = Wod.builder().id(1L).nombre("Old").descripcion("d")
            .diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.AMRAP).build();
        existing.getBloques().add(
            BloqueWod.builder().id(10L).wod(existing).orden(1).nombre("Warm Up").descripcion("5 min").build()
        );

        when(wodRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(wodRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        WodRequest updateReq = WodRequest.builder()
            .nombre("New").descripcion("d").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME)
            .bloques(List.of()) // lista vacía = borrar todos
            .build();

        WodResponse result = wodService.actualizar(1L, updateReq);

        assertThat(result.getBloques()).isEmpty();
    }

    @Test
    void actualizar_null_bloques_mantiene_bloques_existentes() {
        Wod existing = Wod.builder().id(1L).nombre("Old").descripcion("d")
            .diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.AMRAP).build();
        BloqueWod bloqueExistente = BloqueWod.builder()
            .id(10L).wod(existing).orden(1).nombre("Strength").descripcion("5x5 Squat").build();
        existing.getBloques().add(bloqueExistente);

        when(wodRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(wodRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        WodRequest updateReq = WodRequest.builder()
            .nombre("New").descripcion("d").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME)
            .bloques(null) // null = conservar bloques existentes
            .build();

        WodResponse result = wodService.actualizar(1L, updateReq);

        assertThat(result.getBloques()).hasSize(1);
        assertThat(result.getBloques().get(0).getNombre()).isEqualTo("Strength");
    }

    // ── otros ─────────────────────────────────────────────────────────────────

    @Test
    void eliminar_lanza_WodNotFoundException_si_id_no_existe() {
        when(wodRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> wodService.eliminar(99L))
            .isInstanceOf(WodNotFoundException.class);
    }

    @Test
    void listar_retorna_lista_mapeada_a_summaries() {
        Wod w1 = Wod.builder().id(1L).nombre("Grace").diaSemana("Lunes").fecha(FECHA).tipo(TipoWod.FOR_TIME).build();
        Wod w2 = Wod.builder().id(2L).nombre("Fran").diaSemana("Martes").fecha(FECHA.minusDays(1)).tipo(TipoWod.FOR_TIME).build();
        when(wodRepository.findAllByOrderByFechaDesc()).thenReturn(List.of(w1, w2));

        List<WodSummaryResponse> result = wodService.listar();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getNombre()).isEqualTo("Grace");
        assertThat(result.get(0).getFecha()).isEqualTo(FECHA);
    }

    @Test
    void obtenerPorId_lanza_WodNotFoundException_si_no_existe() {
        when(wodRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> wodService.obtenerPorId(99L))
            .isInstanceOf(WodNotFoundException.class);
    }
}
