package com.wodboard;

import com.wodboard.entity.Usuario;
import com.wodboard.entity.Wod;
import com.wodboard.entity.WodCompletado;
import com.wodboard.enums.Escala;
import com.wodboard.enums.Rol;
import com.wodboard.enums.TipoWod;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.repository.WodRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class WodCompletadoConstraintTest {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private WodRepository wodRepository;
    @Autowired private WodCompletadoRepository wodCompletadoRepository;

    @Test
    void unique_constraint_rechaza_duplicado_wod_usuario() {
        Usuario atleta = usuarioRepository.save(Usuario.builder()
            .nombre("Test").email("test@test.com").passwordHash("hash").rol(Rol.ATLETA).build());

        Wod wod = wodRepository.save(Wod.builder()
            .nombre("Test WOD").descripcion("Test desc").diaSemana("Lunes")
            .fecha(LocalDate.now()).tipo(TipoWod.AMRAP).build());

        wodCompletadoRepository.saveAndFlush(WodCompletado.builder()
            .wod(wod).usuario(atleta)
            .completadoEn(LocalDateTime.now()).escala(Escala.RX).build());

        assertThatThrownBy(() ->
            wodCompletadoRepository.saveAndFlush(WodCompletado.builder()
                .wod(wod).usuario(atleta)
                .completadoEn(LocalDateTime.now()).escala(Escala.SCALED).build())
        ).isInstanceOf(Exception.class);
    }
}
