package br.edu.eventif.security;

import java.util.Optional;

import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarios;

    @InjectMocks
    private UsuarioDetailsService service;

    @Test
    void normalizesEmailAndMapsOnlyThePersistedAdminRole() {
        Usuario admin = usuario(true, Perfil.ADMIN);

        UserDetails details = service.loadUserByUsername("  ADMIN@EventIF.Test  ");

        assertThat(details.getUsername()).isEqualTo(admin.getEmail());
        assertThat(details.getPassword()).isEqualTo(admin.getSenha());
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly(Perfil.ADMIN);
    }

    @Test
    void mapsDisabledAccountAndMultipleRoles() {
        usuario(false, Perfil.PARTICIPANTE, Perfil.ORGANIZADOR);

        UserDetails details = service.loadUserByUsername("admin@eventif.test");

        assertThat(details.isEnabled()).isFalse();
        assertThat(details.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder(Perfil.PARTICIPANTE, Perfil.ORGANIZADOR);
    }

    @Test
    void rejectsUnknownUser() {
        assertThatThrownBy(() -> service.loadUserByUsername("desconhecido@eventif.test"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    private Usuario usuario(boolean ativo, String... roles) {
        Usuario usuario = new Usuario("Conta de teste", "admin@eventif.test", "hash-ficticio", ativo);
        for (String role : roles) {
            usuario.adicionarPerfil(new Perfil(role));
        }
        when(usuarios.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        return usuario;
    }
}
