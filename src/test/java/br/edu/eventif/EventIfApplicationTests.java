package br.edu.eventif;

import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste mínimo de contexto para validar o test harness contínuo.
 * Usa o perfil {@code test} (H2 em memória) conforme a restrição tecnológica.
 */
@SpringBootTest(properties = {
        "ADMIN_EMAIL=admin@eventif.test",
        "ADMIN_NAME=Administrador de Teste",
        "ADMIN_PASSWORD=senha-contexto-ficticia"
})@ActiveProfiles("test")
class EventIfApplicationTests {

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void contextLoadsWithOnlyTheRequiredAdminAccount() {
        assertThat(usuarios.findAll()).extracting(Usuario::getEmail).containsExactly("admin@eventif.test");
    }
}
