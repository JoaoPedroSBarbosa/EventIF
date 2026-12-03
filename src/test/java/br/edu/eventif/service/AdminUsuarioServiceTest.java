package br.edu.eventif.service;

import java.util.Optional;

import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.AcaoPerfilOrganizador;
import br.edu.eventif.exception.UsuarioNaoEncontradoException;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarios;

    @Mock
    private PerfilRepository perfis;

    @InjectMocks
    private AdminUsuarioService service;

    @Test
    void rejectsMissingUserBeforeLookingUpProfile() {
        when(usuarios.buscarPorIdParaAlterarPerfis(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.alterarPerfilOrganizador(10L, AcaoPerfilOrganizador.CONCEDER))
                .isInstanceOf(UsuarioNaoEncontradoException.class);
        verifyNoInteractions(perfis);
    }

    @Test
    void rejectsMissingOrganizerProfileWithoutChangingUser() {
        Usuario usuario = new Usuario("Pessoa", "pessoa@eventif.test", "hash-ficticio", false);
        Perfil participante = new Perfil(Perfil.PARTICIPANTE);
        usuario.adicionarPerfil(participante);
        when(usuarios.buscarPorIdParaAlterarPerfis(10L)).thenReturn(Optional.of(usuario));
        when(perfis.findByNome(Perfil.ORGANIZADOR)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.alterarPerfilOrganizador(10L, AcaoPerfilOrganizador.CONCEDER))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ROLE_ORGANIZADOR");
        assertThat(usuario.getPerfis()).containsExactly(participante);
    }
}
