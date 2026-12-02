package br.edu.eventif.config;

import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-seed;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL= ADMIN@EventIF.Local ",
        "ADMIN_NAME=Administrador de Teste",
        "ADMIN_PASSWORD=senha-admin-ficticia",
        "DEMO_PARTICIPANTE_EMAIL=participante@eventif.local",
        "DEMO_ORGANIZADOR_EMAIL=organizador@eventif.local",
        "DEMO_USERS_PASSWORD=senha-demo-ficticia"
})
@ActiveProfiles({"dev", "test"})
@ExtendWith(OutputCaptureExtension.class)
@Transactional
class UsuarioSeedIntegrationTest {

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PerfilRepository perfis;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private UsuarioSeedRunner runner;

    @Autowired
    private ApplicationContext context;

    @Test
    void seedsAllRolesAndUsersAndPreservesThemOnRerun(CapturedOutput output) throws Exception {
        assertThat(context.getBeansOfType(PasswordEncoder.class)).hasSize(1);
        assertThat(perfis.findAll()).extracting(Perfil::getNome)
                .containsExactlyInAnyOrder(Perfil.ADMIN, Perfil.PARTICIPANTE, Perfil.ORGANIZADOR);
        Usuario admin = assertSeedUser("admin@eventif.local", Perfil.ADMIN, "senha-admin-ficticia");
        assertSeedUser("participante@eventif.local", Perfil.PARTICIPANTE, "senha-demo-ficticia");
        assertSeedUser("organizador@eventif.local", Perfil.ORGANIZADOR, "senha-demo-ficticia");
        String originalHash = admin.getSenha();

        runner.run(null);

        assertThat(usuarios.count()).isEqualTo(3);
        assertThat(perfis.count()).isEqualTo(3);
        assertThat(usuarios.findByEmail(admin.getEmail()).orElseThrow().getSenha()).isEqualTo(originalHash);
        assertThat(output.getAll()).doesNotContain("senha-admin-ficticia", "senha-demo-ficticia",
                "Using generated security password", originalHash);
    }

    @Test
    void rejectsDuplicateEmailAtDatabaseLevel() {
        Usuario duplicado = new Usuario("Duplicado", "admin@eventif.local", "hash-ficticio", true);

        assertThatThrownBy(() -> usuarios.saveAndFlush(duplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Usuario assertSeedUser(String email, String role, String password) {
        Usuario usuario = usuarios.findByEmail(email).orElseThrow();
        assertThat(usuario.isAtivo()).isTrue();
        assertThat(usuario.getPerfis()).extracting(Perfil::getNome).containsExactly(role);
        assertThat(encoder.matches(password, usuario.getSenha())).isTrue();
        return usuario;
    }
}
