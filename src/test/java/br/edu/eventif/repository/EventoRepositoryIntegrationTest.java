package br.edu.eventif.repository;

import java.time.LocalDateTime;

import br.edu.eventif.entity.Categoria;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.StatusEvento;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class EventoRepositoryIntegrationTest {

    @Autowired
    private CategoriaRepository categorias;

    @Autowired
    private EventoRepository eventos;

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void filtersPublishedEventsByCategoryAndReturnsAPage() {
        Categoria tecnologia = categorias.save(new Categoria("Tecnologia"));
        Categoria educacao = categorias.save(new Categoria("Educação"));
        Usuario organizador = usuarios.save(new Usuario("Organizador", "org@eventif.test", "hash", true));

        salvarEvento("Evento A", tecnologia, organizador, StatusEvento.PUBLICADO);
        salvarEvento("Evento B", tecnologia, organizador, StatusEvento.PUBLICADO);
        salvarEvento("Evento C", educacao, organizador, StatusEvento.PUBLICADO);
        salvarEvento("Rascunho", tecnologia, organizador, StatusEvento.RASCUNHO);

        Page<Evento> primeiraPagina = eventos.findByStatusAndCategoriaId(
                StatusEvento.PUBLICADO, tecnologia.getId(), PageRequest.of(0, 1));
        Page<Evento> eventosPublicados = eventos.findByStatus(StatusEvento.PUBLICADO, PageRequest.of(0, 10));

        assertThat(primeiraPagina.getTotalElements()).isEqualTo(2);
        assertThat(primeiraPagina.getContent()).hasSize(1);
        assertThat(eventosPublicados.getTotalElements()).isEqualTo(3);
        assertThat(eventosPublicados.getContent()).allMatch(evento -> evento.getStatus() == StatusEvento.PUBLICADO);
    }

    @Test
    void categoryCanBeDisassociatedWithoutDeletingItsEvents() {
        Categoria categoria = categorias.save(new Categoria("Tecnologia"));
        Usuario organizador = usuarios.save(new Usuario("Organizador", "org2@eventif.test", "hash", true));
        Evento evento = salvarEvento("Evento associado", categoria, organizador, StatusEvento.PUBLICADO);
        Long eventoId = evento.getId();
        Long categoriaId = categoria.getId();

        int alterados = eventos.desassociarCategoria(categoriaId);
        categorias.deleteById(categoriaId);
        eventos.flush();

        assertThat(alterados).isEqualTo(1);
        assertThat(eventos.findById(eventoId)).isPresent()
                .get()
                .extracting(Evento::getCategoria)
                .isNull();
        assertThat(categorias.findById(categoriaId)).isEmpty();
    }

    private Evento salvarEvento(String titulo, Categoria categoria, Usuario organizador, StatusEvento status) {
        LocalDateTime inicio = LocalDateTime.now().plusDays(10);
        Evento evento = new Evento(titulo, "Descrição", "Local", inicio, inicio.plusDays(1), categoria, organizador);
        evento.setStatus(status);
        return eventos.saveAndFlush(evento);
    }
}
