package br.edu.eventif.service;

import java.sql.SQLException;
import java.util.Optional;

import br.edu.eventif.dto.CadastroForm;
import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.exception.EmailJaCadastradoException;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastroServiceTest {

    @Mock
    private UsuarioRepository usuarios;

    @Mock
    private PerfilRepository perfis;

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private CadastroService cadastro;

    @Test
    void createsActiveParticipantWithNormalizedEmailAndEncodedPassword() {
        prepareParticipant();

        cadastro.cadastrar(form());

        ArgumentCaptor<Usuario> saved = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(saved.capture());
        assertThat(saved.getValue().getEmail()).isEqualTo("pessoa@eventif.test");
        assertThat(saved.getValue().getSenha()).isEqualTo("hash-ficticio");
        assertThat(saved.getValue().isAtivo()).isTrue();
        assertThat(saved.getValue().getPerfis()).extracting(Perfil::getNome).containsExactly(Perfil.PARTICIPANTE);
    }

    @Test
    void rejectsExistingNormalizedEmailBeforeEncoding() {
        when(usuarios.findByEmail("pessoa@eventif.test"))
                .thenReturn(Optional.of(new Usuario("Pessoa", "pessoa@eventif.test", "hash", true)));

        assertThatThrownBy(() -> cadastro.cadastrar(form())).isInstanceOf(EmailJaCadastradoException.class);
        verifyNoInteractions(perfis, encoder);
    }

    @Test
    void translatesUniqueConstraintViolationAfterInitialLookup() {
        prepareParticipant();
        var constraint = new ConstraintViolationException("Restrição única", new SQLException("Duplicado", "23505"),
                "uk_email");
        when(usuarios.save(any())).thenThrow(new DataIntegrityViolationException("Falha de persistência", constraint));

        assertThatThrownBy(() -> cadastro.cadastrar(form())).isInstanceOf(EmailJaCadastradoException.class);
    }

    @Test
    void preservesOtherIntegrityErrors() {
        prepareParticipant();
        var failure = new DataIntegrityViolationException("Falha de persistência",
                new ConstraintViolationException("Campo obrigatório", new SQLException("Nulo", "23502"), null));
        when(usuarios.save(any())).thenThrow(failure);

        assertThatThrownBy(() -> cadastro.cadastrar(form())).isSameAs(failure);
    }

    @Test
    void failsWhenParticipantRoleIsMissing() {
        assertThatThrownBy(() -> cadastro.cadastrar(form()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("perfil de participante");
        verifyNoInteractions(encoder);
    }

    private void prepareParticipant() {
        when(perfis.findByNome(Perfil.PARTICIPANTE)).thenReturn(Optional.of(new Perfil(Perfil.PARTICIPANTE)));
        when(encoder.encode("senha-ficticia")).thenReturn("hash-ficticio");
    }

    private CadastroForm form() {
        CadastroForm form = new CadastroForm();
        form.setNome("Pessoa");
        form.setEmail("  PESSOA@EventIF.Test  ");
        form.setSenha("senha-ficticia");
        return form;
    }
}
