package br.edu.eventif.config;

import java.util.Optional;

import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioSeedRunnerTest {

    @Mock
    private UsuarioRepository usuarios;

    @Mock
    private PerfilRepository perfis;

    @Mock
    private PasswordEncoder encoder;

    private final MockEnvironment environment = new MockEnvironment()
            .withProperty("ADMIN_EMAIL", "  ADMIN@EventIF.Local ")
            .withProperty("ADMIN_NAME", "Administrador de Teste")
            .withProperty("ADMIN_PASSWORD", "admin-ficticio");

    private UsuarioSeedRunner runner;

    @BeforeEach
    void setUp() {
        runner = new UsuarioSeedRunner(usuarios, perfis, encoder, environment);
    }

    @Test
    void createsMissingAdminWithEncodedPassword() {
        when(perfis.save(any(Perfil.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(encoder.encode("admin-ficticio")).thenReturn("hash-ficticio");

        runner.run(null);

        verify(encoder).encode("admin-ficticio");
        verify(usuarios).save(argThat(usuario ->
                usuario.getEmail().equals("admin@eventif.local")
                        && usuario.getSenha().equals("hash-ficticio")
                        && usuario.isAtivo()
                        && usuario.getPerfis().stream().anyMatch(perfil -> Perfil.ADMIN.equals(perfil.getNome()))));
    }

    @Test
    void preservesExistingAdmin() {
        Usuario admin = new Usuario("Administrador existente", "admin@eventif.local", "hash-existente", true);
        admin.adicionarPerfil(new Perfil(Perfil.ADMIN));
        when(usuarios.findByEmail("admin@eventif.local")).thenReturn(Optional.of(admin));

        runner.run(null);

        verify(usuarios, never()).save(any(Usuario.class));
        verifyNoInteractions(encoder);
    }

    @Test
    void rejectsExistingAccountWithoutAdminRole() {
        Usuario participante = new Usuario("Participante", "admin@eventif.local", "hash-existente", true);
        participante.adicionarPerfil(new Perfil(Perfil.PARTICIPANTE));
        when(usuarios.findByEmail("admin@eventif.local")).thenReturn(Optional.of(participante));

        assertThatIllegalStateException().isThrownBy(() -> runner.run(null)).withMessageContaining("sem ROLE_ADMIN");
        verify(usuarios, never()).save(any(Usuario.class));
        verifyNoInteractions(encoder);
    }

    @Test
    void rejectsBlankAdminPasswordWhenCreatingAccount() {
        environment.withProperty("ADMIN_PASSWORD", "   ");

        assertThatIllegalStateException().isThrownBy(() -> runner.run(null))
                .withMessageContaining("Defina ADMIN_PASSWORD");
        verify(usuarios, never()).save(any(Usuario.class));
        verifyNoInteractions(encoder);
    }

    @Test
    void rejectsAdminPasswordShorterThanEightCharactersWhenCreatingAccount() {
        environment.withProperty("ADMIN_PASSWORD", "1234567");

        assertThatIllegalStateException().isThrownBy(() -> runner.run(null))
                .withMessageContaining("ADMIN_PASSWORD deve ter pelo menos 8 caracteres");
        verify(usuarios, never()).save(any(Usuario.class));
        verifyNoInteractions(encoder);
    }

    @Test
    void rejectsEmailsThatCollideAfterNormalizationBeforeWriting() {
        environment.setActiveProfiles("dev");
        environment.withProperty("DEMO_ORGANIZADOR_EMAIL", "  PARTICIPANTE@EventIF.Local  ");

        assertThatIllegalStateException().isThrownBy(() -> runner.run(null))
                .withMessageContaining("devem ser distintos");
        verifyNoInteractions(usuarios, perfis, encoder);
    }
}
