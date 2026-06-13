package com.wodboard.wod;

import com.wodboard.entity.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/wods")
@RequiredArgsConstructor
public class WodController {

    private final WodService wodService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('COACH')")
    public WodResponse crear(@Valid @RequestBody WodRequest request) {
        return wodService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COACH')")
    public WodResponse actualizar(@PathVariable Long id, @Valid @RequestBody WodRequest request) {
        return wodService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('COACH')")
    public void eliminar(@PathVariable Long id) {
        wodService.eliminar(id);
    }

    @GetMapping
    public List<WodSummaryResponse> listar() {
        return wodService.listar();
    }

    @GetMapping("/hoy")
    public ResponseEntity<WodHoyResponse> obtenerWodHoy(Authentication auth) {
        return wodService.obtenerWodHoy(getUsuarioId(auth))
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/{id}/completar")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ATLETA')")
    public WodCompletadoResponse completar(@PathVariable Long id,
                                           @Valid @RequestBody CompletarRequest request,
                                           Authentication auth) {
        return wodService.completar(id, getUsuarioId(auth), request);
    }

    @GetMapping("/semana")
    public List<SemanaItemResponse> obtenerSemana(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return wodService.obtenerSemana(fecha != null ? fecha : LocalDate.now());
    }

    @GetMapping("/{wodId}/asistencia")
    @PreAuthorize("hasRole('COACH')")
    public List<AsistenciaItemResponse> obtenerAsistencia(@PathVariable Long wodId) {
        return wodService.obtenerAsistencia(wodId);
    }

    @PostMapping("/{id}/resetear")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ATLETA')")
    public void resetear(@PathVariable Long id, Authentication auth) {
        wodService.resetear(id, getUsuarioId(auth));
    }

    @GetMapping("/{id}")
    public WodResponse obtenerPorId(@PathVariable Long id) {
        return wodService.obtenerPorId(id);
    }

    private Long getUsuarioId(Authentication auth) {
        return ((Usuario) auth.getPrincipal()).getId();
    }
}
