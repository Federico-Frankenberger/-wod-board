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
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class WodCascadeDeleteTest {

    @Autowired private TestEntityManager entityManager;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private WodRepository wodRepository;
    @Autowired private WodCompletadoRepository wodCompletadoRepository;

    @Test
    void eliminar_wod_elimina_sus_completados_en_cascada() {
        Usuario atleta = usuarioRepository.save(Usuario.builder()
            .nombre("Test").email("test@test.com").passwordHash("hash").rol(Rol.ATLETA).build());

        Wod wod = wodRepository.save(Wod.builder()
            .nombre("WOD Cascade").descripcion("Desc").diaSemana("Martes")
            .fecha(LocalDate.now()).tipo(TipoWod.FOR_TIME).build());

        wodCompletadoRepository.save(WodCompletado.builder()
            .wod(wod).usuario(atleta)
            .completadoEn(LocalDateTime.now()).escala(Escala.RX).build());

        // Flush + clear para que la colección lazy se cargue desde BD en el próximo acceso
        entityManager.flush();
        entityManager.clear();

        assertThat(wodCompletadoRepository.count()).isEqualTo(1);

        // Recargar con colección inicializada para que CascadeType.REMOVE funcione
        Wod reloaded = wodRepository.findById(wod.getId()).orElseThrow();
        reloaded.getCompletados().size();

        wodRepository.delete(reloaded);
        entityManager.flush();

        assertThat(wodCompletadoRepository.count()).isEqualTo(0);
    }
}
