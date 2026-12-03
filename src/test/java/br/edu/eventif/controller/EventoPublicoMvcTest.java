package br.edu.eventif.controller;

import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.enums.StatusInscricao;
import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Inscricao;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-event-seed;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin-seed@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia",
        "DEMO_PARTICIPANTE_EMAIL=participante-seed@eventif.test",
        "DEMO_ORGANIZADOR_EMAIL=organizador-seed@eventif.test",
        "DEMO_USERS_PASSWORD=senha-demo-ficticia"
})
@AutoConfigureMockMvc
@ActiveProfiles({"dev", "test"})
@Transactional
class EventoPublicoMvcTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EventoRepository eventos;

    @Autowired
    private AtividadeRepository atividades;

    @Autowired
    private InscricaoRepository inscricoes;

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void homeExibeEventosPublicadosDoBanco() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Jornada de Tecnologia Aplicada")))
                .andExpect(content().string(not(containsString("A listagem de eventos será exibida aqui."))));
    }

    @Test
    void detalhesExibeAtividadesDoEventoPublicado() throws Exception {
        Long eventoId = eventos.findByStatus(StatusEvento.PUBLICADO, PageRequest.of(0, 1))
                .getContent().get(0).getId();

        mvc.perform(get("/eventos/{id}", eventoId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Jornada de Tecnologia Aplicada")))
                .andExpect(content().string(containsString("Desenvolvimento de aplicações")))
                .andExpect(content().string(containsString("Vagas totais:")))
                .andExpect(content().string(containsString("Vagas restantes:")))
                .andExpect(content().string(containsString("Entre para se inscrever")));
    }

    @Test
    void vagasRestantesConsideramSomenteInscricoesAtivas() throws Exception {
        Long eventoId = eventos.findByStatus(StatusEvento.PUBLICADO, PageRequest.of(0, 1))
                .getContent().get(0).getId();
        Atividade atividade = atividades.findByEventoId(eventoId).get(0);
        Usuario participante = usuarios.findByEmail("participante-seed@eventif.test").orElseThrow();
        inscricoes.save(new Inscricao(participante, atividade, java.time.LocalDateTime.now()));

        mvc.perform(get("/eventos/{id}", eventoId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vagas restantes:</strong> <span>" + (atividade.getVagas() - 1))));

        inscricoes.findByUsuarioIdAndAtividadeId(participante.getId(), atividade.getId()).orElseThrow().cancelar();
        mvc.perform(get("/eventos/{id}", eventoId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vagas restantes:</strong> <span>" + atividade.getVagas())));
        assertThat(inscricoes.countByAtividadeIdAndStatus(atividade.getId(), StatusInscricao.ATIVA)).isZero();
    }
}
