package com.wodboard;

import com.wodboard.config.DataSeeder;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.repository.WodRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({DataSeeder.class, DataSeederIdempotencyTest.TestConfig.class})
class DataSeederIdempotencyTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }
    }

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private WodRepository wodRepository;
    @Autowired private WodCompletadoRepository wodCompletadoRepository;
    @Autowired private DataSeeder dataSeeder;

    @Test
    void seeder_no_duplica_datos_en_segundo_run() throws Exception {
        dataSeeder.run(null);
        dataSeeder.run(null);

        assertThat(usuarioRepository.count()).isEqualTo(13);  // 1 coach + 12 atletas
        assertThat(wodRepository.count()).isEqualTo(7);       // 5 pasados + hoy + mañana
        assertThat(wodCompletadoRepository.count()).isEqualTo(48); // ver DataSeeder
    }
}
