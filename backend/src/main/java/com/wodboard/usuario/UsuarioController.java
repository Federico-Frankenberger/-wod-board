package com.wodboard.usuario;

import com.wodboard.entity.Usuario;
import com.wodboard.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ATLETA')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/historial")
    public List<HistorialItemResponse> historial(Authentication auth) {
        return usuarioService.obtenerHistorial(getUsuarioId(auth));
    }

    @GetMapping("/racha")
    public RachaResponse racha(Authentication auth) {
        return usuarioService.calcularRacha(getUsuarioId(auth));
    }

    private Long getUsuarioId(Authentication auth) {
        return ((Usuario) auth.getPrincipal()).getId();
    }
}
