package br.edu.eventif.service;

import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.AcaoPerfilOrganizador;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-admin-organizador;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@ActiveProfiles("test")
class AdminUsuarioOrganizadorIntegrationTest {

    @Autowired
    private AdminUsuarioService service;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PerfilRepository perfis;

    @Autowired
    private TransactionTemplate transacoes;

    @Test
    void grantsOrganizerToParticipantTwiceAndPersistsOneLink() {
        Long id = criarUsuario("participante", false, Perfil.PARTICIPANTE);

        service.alterarPerfilOrganizador(id, AcaoPerfilOrganizador.CONCEDER);
        service.alterarPerfilOrganizador(id, AcaoPerfilOrganizador.CONCEDER);

        transacoes.executeWithoutResult(status -> {
            Usuario usuario = usuarios.findById(id).orElseThrow();
            Perfil organizador = perfis.findByNome(Perfil.ORGANIZADOR).orElseThrow();
            assertThat(usuario.getPerfis()).extracting(Perfil::getNome)
                    .containsExactlyInAnyOrder(Perfil.PARTICIPANTE, Perfil.ORGANIZADOR);
            assertThat(organizador.getUsuarios()).extracting(Usuario::getId).containsOnlyOnce(id);
            assertThat(usuario.getNome()).isEqualTo("participante");
            assertThat(usuario.getEmail()).isEqualTo("participante@eventif.test");
            assertThat(usuario.getSenha()).isEqualTo("hash-ficticio");
            assertThat(usuario.isAtivo()).isFalse();
        });
    }

    @Test
    void revokesOrganizerTwiceAndPreservesOtherRolesAfterReload() {
        Long id = criarUsuario("multiperfil", true, Perfil.PARTICIPANTE, Perfil.ADMIN, Perfil.ORGANIZADOR);

        service.alterarPerfilOrganizador(id, AcaoPerfilOrganizador.RETIRAR);
        service.alterarPerfilOrganizador(id, AcaoPerfilOrganizador.RETIRAR);

        transacoes.executeWithoutResult(status -> {
            Usuario usuario = usuarios.findById(id).orElseThrow();
            Perfil organizador = perfis.findByNome(Perfil.ORGANIZADOR).orElseThrow();
            assertThat(usuario.getPerfis()).extracting(Perfil::getNome)
                    .containsExactlyInAnyOrder(Perfil.PARTICIPANTE, Perfil.ADMIN);
            assertThat(organizador.getUsuarios()).extracting(Usuario::getId).doesNotContain(id);
            assertThat(usuario.isAtivo()).isTrue();
            assertThat(usuario.getSenha()).isEqualTo("hash-ficticio");
        });
    }

    private Long criarUsuario(String nome, boolean ativo, String... nomesPerfis) {
        return transacoes.execute(status -> {
            Usuario usuario = new Usuario(nome, nome + "@eventif.test", "hash-ficticio", ativo);
            for (String nomePerfil : nomesPerfis) {
                usuario.adicionarPerfil(perfis.findByNome(nomePerfil).orElseThrow());
            }
            return usuarios.save(usuario).getId();
        });
    }
}
