package br.edu.eventif.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import br.edu.eventif.dto.AdminUsuarioResumo;
import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-admin-lista;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "ADMIN_EMAIL=admin@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@ActiveProfiles("test")
class AdminUsuarioServiceIntegrationTest {

    @Autowired
    private AdminUsuarioService admin;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PerfilRepository perfis;

    @Autowired
    private TransactionTemplate transacoes;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void pagesByNameAndIdAndLoadsProfilesInBatch() {
        List<Long> ids = transacoes.execute(status -> {
            Perfil participante = perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow();
            Perfil organizador = perfis.findByNome(Perfil.ORGANIZADOR).orElseThrow();
            List<Long> persistidos = new ArrayList<>();
            for (int i = 0; i < 21; i++) {
                Usuario usuario = new Usuario("Ana", "ana" + i + "@eventif.test", "hash-ficticio", i != 0);
                if (i != 1) {
                    usuario.adicionarPerfil(participante);
                }
                if (i == 0) {
                    usuario.adicionarPerfil(organizador);
                }
                persistidos.add(usuarios.save(usuario).getId());
            }
            return persistidos;
        });
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        long antes = statistics.getPrepareStatementCount();

        Page<AdminUsuarioResumo> primeira = admin.listar(Pageable.unpaged());

        assertThat(statistics.getPrepareStatementCount() - antes).isEqualTo(3);
        assertThat(primeira.getTotalElements()).isEqualTo(22);
        assertThat(primeira.getTotalPages()).isEqualTo(2);
        assertThat(primeira.getSize()).isEqualTo(20);
        assertThat(primeira.getNumberOfElements()).isEqualTo(20);
        assertThat(primeira.getContent().getFirst().email()).isEqualTo("admin@eventif.test");
        assertThat(primeira.getContent().subList(1, 20)).extracting(AdminUsuarioResumo::id)
                .containsExactlyElementsOf(ids.subList(0, 19));
        assertThat(primeira.getContent().get(1).perfis()).containsExactly(Perfil.ORGANIZADOR, Perfil.PARTICIPANTE);
        assertThat(primeira.getContent().get(1).ativo()).isFalse();
        assertThat(primeira.getContent().get(2).perfis()).isEmpty();

        Page<AdminUsuarioResumo> segunda = admin.listar(PageRequest.of(1, 20));
        assertThat(segunda.getTotalElements()).isEqualTo(22);
        assertThat(segunda.getContent()).extracting(AdminUsuarioResumo::id)
                .containsExactlyElementsOf(ids.subList(19, 21));
        assertThat(admin.listar(PageRequest.of(2, 20))).isEmpty();
    }

    @Test
    void dtoExposesOnlyTheAdministrativeListFields() {
        assertThat(Arrays.stream(AdminUsuarioResumo.class.getRecordComponents()).map(component -> component.getName()))
                .containsExactly("id", "nome", "email", "perfis", "ativo");
    }
}
