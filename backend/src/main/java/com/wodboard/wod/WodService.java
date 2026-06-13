package com.wodboard.wod;

import com.wodboard.entity.BloqueWod;
import com.wodboard.entity.Usuario;
import com.wodboard.entity.Wod;
import com.wodboard.entity.WodCompletado;
import com.wodboard.enums.EstadoEjecucion;
import com.wodboard.exception.WodNoEsDeHoyException;
import com.wodboard.exception.WodNotFoundException;
import com.wodboard.exception.WodYaCompletadoException;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.repository.WodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WodService {

    private final WodRepository wodRepository;
    private final WodCompletadoRepository wodCompletadoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public WodResponse crear(WodRequest req) {
        Wod wod = Wod.builder()
            .nombre(req.getNombre())
            .descripcion(req.getDescripcion())
            .diaSemana(req.getDiaSemana())
            .fecha(req.getFecha())
            .tipo(req.getTipo())
            .build();
        if (req.getBloques() != null) {
            for (int i = 0; i < req.getBloques().size(); i++) {
                wod.getBloques().add(toBloque(req.getBloques().get(i), wod, i + 1));
            }
        }
        return toResponse(wodRepository.save(wod));
    }

    @Transactional
    public WodResponse actualizar(Long id, WodRequest req) {
        Wod wod = wodRepository.findById(id)
            .orElseThrow(() -> new WodNotFoundException(id));
        wod.setNombre(req.getNombre());
        wod.setDescripcion(req.getDescripcion());
        wod.setDiaSemana(req.getDiaSemana());
        wod.setFecha(req.getFecha());
        wod.setTipo(req.getTipo());
        if (req.getBloques() != null) {
            wod.getBloques().clear();
            for (int i = 0; i < req.getBloques().size(); i++) {
                wod.getBloques().add(toBloque(req.getBloques().get(i), wod, i + 1));
            }
        }
        return toResponse(wodRepository.save(wod));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!wodRepository.existsById(id)) {
            throw new WodNotFoundException(id);
        }
        wodRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<WodSummaryResponse> listar() {
        return wodRepository.findAllByOrderByFechaDesc().stream()
            .map(this::toSummary)
            .toList();
    }

    @Transactional(readOnly = true)
    public WodResponse obtenerPorId(Long id) {
        return toResponse(wodRepository.findById(id)
            .orElseThrow(() -> new WodNotFoundException(id)));
    }

    @Transactional(readOnly = true)
    public Optional<WodHoyResponse> obtenerWodHoy(Long usuarioId) {
        return wodRepository.findFirstByFechaOrderByIdDesc(LocalDate.now())
            .map(wod -> {
                Optional<WodCompletado> miEjecucion = wodCompletadoRepository
                    .findByWodIdAndUsuarioId(wod.getId(), usuarioId);
                return WodHoyResponse.builder()
                    .id(wod.getId())
                    .nombre(wod.getNombre())
                    .descripcion(wod.getDescripcion())
                    .diaSemana(wod.getDiaSemana())
                    .fecha(wod.getFecha())
                    .tipo(wod.getTipo())
                    .completadoPorMi(miEjecucion.isPresent())
                    .estadoMiEjecucion(miEjecucion.map(WodCompletado::getEstado).orElse(null))
                    .duracionMiEjecucion(miEjecucion.map(WodCompletado::getDuracionSegundos).orElse(null))
                    .bloques(wod.getBloques().stream().map(this::toBloqueResponse).toList())
                    .build();
            });
    }

    @Transactional
    public WodCompletadoResponse completar(Long wodId, Long usuarioId, CompletarRequest req) {
        Wod wod = wodRepository.findById(wodId)
            .orElseThrow(() -> new WodNotFoundException(wodId));

        if (!wod.getFecha().equals(LocalDate.now())) {
            throw new WodNoEsDeHoyException();
        }

        if (wodCompletadoRepository.existsByWodIdAndUsuarioId(wodId, usuarioId)) {
            throw new WodYaCompletadoException(wodId);
        }

        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();

        WodCompletado completado = WodCompletado.builder()
            .wod(wod)
            .usuario(usuario)
            .completadoEn(LocalDateTime.now())
            .escala(req.getEscala())
            .nota(req.getNota())
            .duracionSegundos(req.getDuracionSegundos())
            .estado(req.getEstado() != null ? req.getEstado() : EstadoEjecucion.COMPLETADO)
            .build();

        WodCompletado saved = wodCompletadoRepository.save(completado);
        return WodCompletadoResponse.builder()
            .id(saved.getId())
            .wodId(wod.getId())
            .usuarioId(usuario.getId())
            .completadoEn(saved.getCompletadoEn())
            .escala(saved.getEscala())
            .nota(saved.getNota())
            .duracionSegundos(saved.getDuracionSegundos())
            .estado(saved.getEstado())
            .build();
    }

    @Transactional
    public void resetear(Long wodId, Long usuarioId) {
        Wod wod = wodRepository.findById(wodId)
            .orElseThrow(() -> new WodNotFoundException(wodId));

        if (!wod.getFecha().equals(LocalDate.now())) {
            throw new WodNoEsDeHoyException();
        }

        wodCompletadoRepository.findByWodIdAndUsuarioId(wodId, usuarioId)
            .ifPresent(wodCompletadoRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<SemanaItemResponse> obtenerSemana(LocalDate fecha) {
        LocalDate lunes = fecha.with(DayOfWeek.MONDAY);
        LocalDate domingo = lunes.plusDays(6);

        Map<LocalDate, Wod> wodPorFecha = wodRepository
            .findByFechaBetweenOrderByFechaAsc(lunes, domingo)
            .stream()
            .collect(Collectors.toMap(Wod::getFecha, w -> w, (a, b) -> b)); // si hay duplicados, queda el último (mayor id)

        List<SemanaItemResponse> semana = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate dia = lunes.plusDays(i);
            Wod wod = wodPorFecha.get(dia);
            semana.add(SemanaItemResponse.builder()
                .fecha(dia)
                .diaSemana(diaSemana(dia))
                .wod(wod != null ? toSummary(wod) : null)
                .build());
        }
        return semana;
    }

    @Transactional(readOnly = true)
    public List<AsistenciaItemResponse> obtenerAsistencia(Long wodId) {
        if (!wodRepository.existsById(wodId)) {
            throw new WodNotFoundException(wodId);
        }
        return wodCompletadoRepository.findByWodIdOrderByCompletadoEnAsc(wodId).stream()
            .map(wc -> AsistenciaItemResponse.builder()
                .nombre(wc.getUsuario().getNombre())
                .email(wc.getUsuario().getEmail())
                .completadoEn(wc.getCompletadoEn())
                .escala(wc.getEscala())
                .build())
            .toList();
    }

    private WodResponse toResponse(Wod wod) {
        return WodResponse.builder()
            .id(wod.getId())
            .nombre(wod.getNombre())
            .descripcion(wod.getDescripcion())
            .diaSemana(wod.getDiaSemana())
            .fecha(wod.getFecha())
            .tipo(wod.getTipo())
            .bloques(wod.getBloques().stream().map(this::toBloqueResponse).toList())
            .build();
    }

    private BloqueWodResponse toBloqueResponse(BloqueWod b) {
        return BloqueWodResponse.builder()
            .id(b.getId())
            .orden(b.getOrden())
            .nombre(b.getNombre())
            .tipo(b.getTipo())
            .descripcion(b.getDescripcion())
            .observaciones(b.getObservaciones())
            .duracion(b.getDuracion())
            .build();
    }

    private BloqueWod toBloque(BloqueWodRequest req, Wod wod, int orden) {
        return BloqueWod.builder()
            .wod(wod)
            .orden(orden)
            .nombre(req.getNombre())
            .tipo(req.getTipo())
            .descripcion(req.getDescripcion())
            .observaciones(req.getObservaciones())
            .duracion(req.getDuracion())
            .build();
    }

    private WodSummaryResponse toSummary(Wod wod) {
        return WodSummaryResponse.builder()
            .id(wod.getId())
            .nombre(wod.getNombre())
            .diaSemana(wod.getDiaSemana())
            .fecha(wod.getFecha())
            .tipo(wod.getTipo())
            .tiposBloques(wod.getBloques().stream()
                .map(BloqueWod::getTipo)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList()))
            .build();
    }

    private String diaSemana(LocalDate fecha) {
        return switch (fecha.getDayOfWeek()) {
            case MONDAY    -> "Lunes";
            case TUESDAY   -> "Martes";
            case WEDNESDAY -> "Miércoles";
            case THURSDAY  -> "Jueves";
            case FRIDAY    -> "Viernes";
            case SATURDAY  -> "Sábado";
            case SUNDAY    -> "Domingo";
        };
    }
}
