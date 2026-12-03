package br.edu.eventif.entity;

import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class UsuarioPerfilIntegrationTest {

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PerfilRepository perfis;

    @Autowired
    private EntityManager entityManager;

    @Test
    void removesOnlyTheSelectedAssociationOnBothSidesAndPersistsIt() {
        Perfil participante = perfis.save(new Perfil(Perfil.PARTICIPANTE));
        Perfil organizador = perfis.save(new Perfil(Perfil.ORGANIZADOR));
        Usuario usuario = new Usuario("Pessoa", "pessoa@eventif.test", "hash-ficticio", true);
        usuario.adicionarPerfil(participante);
        usuario.adicionarPerfil(organizador);
        usuarios.saveAndFlush(usuario);
        Long usuarioId = usuario.getId();
        Long organizadorId = organizador.getId();
        entityManager.clear();

        Usuario salvo = usuarios.findById(usuarioId).orElseThrow();
        Perfil perfilRemovido = perfis.findById(organizadorId).orElseThrow();
        assertThat(perfilRemovido.getUsuarios()).contains(salvo);

        salvo.removerPerfil(perfilRemovido);
        salvo.removerPerfil(perfilRemovido);
        assertThat(salvo.getPerfis()).extracting(Perfil::getNome).containsExactly(Perfil.PARTICIPANTE);
        assertThat(perfilRemovido.getUsuarios()).doesNotContain(salvo);
        entityManager.flush();
        entityManager.clear();

        assertThat(usuarios.findById(usuarioId).orElseThrow().getPerfis()).extracting(Perfil::getNome)
                .containsExactly(Perfil.PARTICIPANTE);
        assertThat(perfis.findById(organizadorId).orElseThrow().getUsuarios()).isEmpty();
        assertThat(perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow().getUsuarios())
                .extracting(Usuario::getId).containsExactly(usuarioId);
    }
}
