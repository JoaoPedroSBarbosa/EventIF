package br.edu.if.eventif;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Teste mínimo de contexto para validar o test harness contínuo.
 * Usa o perfil {@code test} (H2 em memória) conforme a restrição tecnológica.
 */
@SpringBootTest
@ActiveProfiles("test")
class EventIfApplicationTests {

    @Test
    void contextLoads() {
    }
}