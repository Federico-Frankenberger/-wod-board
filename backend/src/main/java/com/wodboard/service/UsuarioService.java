package com.wodboard.service;

import com.wodboard.dto.request.LoginRequest;
import com.wodboard.dto.request.RegistroRequest;
import com.wodboard.dto.response.AuthResponse;
import com.wodboard.dto.response.UsuarioResponse;
import com.wodboard.entity.Usuario;
import com.wodboard.entity.WodCompletado;
import com.wodboard.exception.EmailDuplicadoException;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.usuario.HistorialItemResponse;
import com.wodboard.usuario.RachaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wodboard.enums.EstadoEjecucion;
import java.time.LocalDate;
import java.util.List;
import java.util.TreeSet;

@Service
@RequiredArgsConstructor
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final WodCompletadoRepository wodCompletadoRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        if (usuarioRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailDuplicadoException(request.getEmail());
        }

        Usuario usuario = Usuario.builder()
            .nombre(request.getNombre())
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .rol(request.getRol())
            .build();

        usuarioRepository.save(usuario);
        String token = jwtService.generarToken(usuario);
        return new AuthResponse(token, toResponse(usuario));
    }

    public AuthResponse autenticar(LoginRequest request) {
        Usuario usuario = (Usuario) loadUserByUsername(request.getEmail());
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        String token = jwtService.generarToken(usuario);
        return new AuthResponse(token, toResponse(usuario));
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        return UsuarioResponse.builder()
            .id(usuario.getId())
            .nombre(usuario.getNombre())
            .email(usuario.getEmail())
            .rol(usuario.getRol())
            .build();
    }

    @Transactional(readOnly = true)
    public List<HistorialItemResponse> obtenerHistorial(Long usuarioId) {
        return wodCompletadoRepository.findByUsuarioIdOrderByCompletadoEnDesc(usuarioId).stream()
            .map(wc -> HistorialItemResponse.builder()
                .wodId(wc.getWod().getId())
                .nombreWod(wc.getWod().getNombre())
                .tipoWod(wc.getWod().getTipo())
                .fechaWod(wc.getWod().getFecha())
                .completadoEn(wc.getCompletadoEn())
                .escala(wc.getEscala())
                .nota(wc.getNota())
                .duracionSegundos(wc.getDuracionSegundos())
                .estado(wc.getEstado())
                .build())
            .toList();
    }

    @Transactional(readOnly = true)
    public RachaResponse calcularRacha(Long usuarioId) {
        List<WodCompletado> todos = wodCompletadoRepository.findByUsuarioIdOrderByCompletadoEnDesc(usuarioId);

        LocalDate today = LocalDate.now();

        // Si hoy fue abandonado la racha se corta de inmediato
        boolean abandonadoHoy = todos.stream()
            .anyMatch(wc -> wc.getEstado() == EstadoEjecucion.ABANDONADO
                         && wc.getWod().getFecha().equals(today));

        if (abandonadoHoy) {
            return RachaResponse.builder().rachaActual(0).rachaMaxima(calcularRachaMaxima(todos)).build();
        }

        // Solo días con COMPLETADO cuentan; ABANDONADO en días anteriores crea gap natural
        List<LocalDate> fechas = todos.stream()
            .filter(wc -> wc.getEstado() == EstadoEjecucion.COMPLETADO)
            .map(wc -> wc.getWod().getFecha())
            .distinct()
            .sorted((a, b) -> b.compareTo(a))
            .toList();

        if (fechas.isEmpty()) {
            return RachaResponse.builder().rachaActual(0).rachaMaxima(0).build();
        }

        // Racha actual: válida si la más reciente es hoy o ayer
        // (ayer: el atleta aún no hizo el WOD de hoy, la racha sigue activa hasta medianoche)
        int rachaActual = 0;
        LocalDate fechaInicioRacha = null;

        LocalDate masReciente = fechas.get(0);
        if (masReciente.equals(today) || masReciente.equals(today.minusDays(1))) {
            rachaActual = 1;
            fechaInicioRacha = masReciente;
            for (int i = 1; i < fechas.size(); i++) {
                if (fechas.get(i).equals(fechas.get(i - 1).minusDays(1))) {
                    rachaActual++;
                    fechaInicioRacha = fechas.get(i);
                } else {
                    break;
                }
            }
        }

        return RachaResponse.builder()
            .rachaActual(rachaActual)
            .rachaMaxima(calcularRachaMaxima(todos))
            .fechaInicioRachaActual(rachaActual > 0 ? fechaInicioRacha : null)
            .build();
    }

    private int calcularRachaMaxima(List<WodCompletado> todos) {
        List<LocalDate> fechas = todos.stream()
            .filter(wc -> wc.getEstado() == EstadoEjecucion.COMPLETADO)
            .map(wc -> wc.getWod().getFecha())
            .distinct()
            .sorted((a, b) -> b.compareTo(a))
            .toList();

        if (fechas.isEmpty()) return 0;

        int rachaMaxima = 0;
        int rachaTemp = 1;
        for (int i = 1; i < fechas.size(); i++) {
            if (fechas.get(i).equals(fechas.get(i - 1).minusDays(1))) {
                rachaTemp++;
            } else {
                rachaMaxima = Math.max(rachaMaxima, rachaTemp);
                rachaTemp = 1;
            }
        }
        return Math.max(rachaMaxima, rachaTemp);
    }
}
