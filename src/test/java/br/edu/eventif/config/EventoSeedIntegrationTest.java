package br.edu.eventif.config;

import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.CategoriaRepository;
import br.edu.eventif.repository.EventoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-event-seed;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin-seed@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia",
        "DEMO_PARTICIPANTE_EMAIL=participante-seed@eventif.test",
        "DEMO_ORGANIZADOR_EMAIL=organizador-seed@eventif.test",
        "DEMO_USERS_PASSWORD=senha-demo-ficticia"
})
@ActiveProfiles({"dev", "test"})
@Transactional
class EventoSeedIntegrationTest {

    @Autowired
    private CategoriaRepository categorias;

    @Autowired
    private EventoRepository eventos;

    @Autowired
    private AtividadeRepository atividades;

    @Autowired
    private EventoSeedRunner runner;

    @Test
    void seedsTwoPublishedEventsWithTwoActivitiesAndIsIdempotent() throws Exception {
        assertThat(categorias.count()).isEqualTo(2);
        assertThat(eventos.count()).isEqualTo(2);
        assertThat(atividades.count()).isEqualTo(4);
        assertThat(eventos.findByStatus(StatusEvento.PUBLICADO, PageRequest.of(0, 10)).getContent())
                .hasSize(2);
        assertThat(categorias.findAll()).extracting(categoria -> categoria.getNome())
                .containsExactlyInAnyOrder("Tecnologia", "Educação");

        runner.run(null);

        assertThat(categorias.count()).isEqualTo(2);
        assertThat(eventos.count()).isEqualTo(2);
        assertThat(atividades.count()).isEqualTo(4);
    }
}
