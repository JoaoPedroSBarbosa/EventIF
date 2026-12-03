package br.edu.eventif.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Inscricao;
import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-organizador-mvc;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin-organizador@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrganizadorEventoMvcTest {

    private static final String EMAIL = "organizador-mvc@eventif.test";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PerfilRepository perfis;

    @Autowired
    private EventoRepository eventos;

    @Autowired
    private AtividadeRepository atividades;

    @Autowired
    private InscricaoRepository inscricoes;

    @BeforeEach
    void criarOrganizador() {
        Usuario organizador = new Usuario("Organizador de teste", EMAIL, "hash-teste", true);
        organizador.adicionarPerfil(perfis.findByNome(Perfil.ORGANIZADOR).orElseThrow());
        usuarios.save(organizador);
    }

    @Test
    void criaAtualizaEListaEventoProprioComoRascunho() throws Exception {
        mvc.perform(get("/organizador/eventos/novo").with(autenticado()))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/formulario-evento"))
                .andExpect(content().string(containsString("name=\"dataInicio\"")));

        mvc.perform(post("/organizador/eventos").with(autenticado()).with(csrf())
                        .param("titulo", "Evento do teste")
                        .param("descricao", "Descrição")
                        .param("local", "Auditório")
                        .param("dataInicio", "2027-01-10T09:00")
                        .param("dataFim", "2027-01-10T17:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/organizador/eventos"))
                .andExpect(flash().attribute("mensagemSucesso", "Evento criado como rascunho."));

        var evento = eventos.findByOrganizadorId(usuarios.findByEmail(EMAIL).orElseThrow().getId(),
                PageRequest.of(0, 10)).getContent().get(0);
        assertThat(evento.getStatus()).isEqualTo(StatusEvento.RASCUNHO);
        assertThat(evento.getCategoria()).isNull();
        mvc.perform(get("/organizador/eventos/{id}/editar", evento.getId()).with(autenticado()))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/formulario-evento"));
        mvc.perform(post("/organizador/eventos/{id}", evento.getId()).with(autenticado()).with(csrf())
                        .param("titulo", "Evento atualizado")
                        .param("descricao", "Descrição atualizada")
                        .param("local", "Auditório")
                        .param("dataInicio", "2027-01-10T09:00")
                        .param("dataFim", "2027-01-10T17:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("mensagemSucesso", "Evento atualizado com sucesso."));
        mvc.perform(get("/organizador/eventos").with(autenticado()))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/meus-eventos"))
                .andExpect(content().string(containsString("Evento atualizado")));
    }

    @Test
    void aplicaCicloDeEstadosDoEventoEPermitePublicarSemAtividades() throws Exception {
        Long id = criarEvento();

        acao(id, "PUBLICAR").andExpect(status().is3xxRedirection());
        assertThat(eventos.findById(id).orElseThrow().getStatus()).isEqualTo(StatusEvento.PUBLICADO);
        acao(id, "INICIAR");
        assertThat(eventos.findById(id).orElseThrow().getStatus()).isEqualTo(StatusEvento.EVENTO_INICIADO);
        acao(id, "DESPUBLICAR");
        assertThat(eventos.findById(id).orElseThrow().getStatus()).isEqualTo(StatusEvento.RASCUNHO);
        acao(id, "PUBLICAR");
        acao(id, "INICIAR");
        acao(id, "ENCERRAR");
        assertThat(eventos.findById(id).orElseThrow().getStatus()).isEqualTo(StatusEvento.EVENTO_ENCERRADO);
        acao(id, "REABRIR");
        assertThat(eventos.findById(id).orElseThrow().getStatus()).isEqualTo(StatusEvento.PUBLICADO);
        acao(id, "DESPUBLICAR");
        assertThat(eventos.findById(id).orElseThrow().getStatus()).isEqualTo(StatusEvento.RASCUNHO);

        acao(id, "ENCERRAR")
                .andExpect(flash().attribute("mensagemErro", "Somente eventos iniciados podem ser encerrados."));
        assertThat(eventos.findById(id).orElseThrow().getStatus()).isEqualTo(StatusEvento.RASCUNHO);
    }

    @Test
    void rejeitaFimDoEventoAnteriorAoInicio() throws Exception {
        mvc.perform(post("/organizador/eventos").with(autenticado()).with(csrf())
                        .param("titulo", "Evento com datas inválidas")
                        .param("descricao", "Descrição")
                        .param("local", "Auditório")
                        .param("dataInicio", "2027-01-10T17:00")
                        .param("dataFim", "2027-01-10T09:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/formulario-evento"))
                .andExpect(content().string(containsString("O encerramento deve ser igual ou posterior ao início.")));
        assertThat(eventos.count()).isZero();
    }

    @Test
    void rejeitaReducaoDoPeriodoQueDeixaAtividadeForaDoEvento() throws Exception {
        Long eventoId = criarEvento();
        var eventoAntes = eventos.findById(eventoId).orElseThrow();
        LocalDateTime inicioAtividade = eventoAntes.getDataInicio().plusHours(2);
        atividades.save(new Atividade("Atividade existente", "Oficina", null, inicioAtividade,
                inicioAtividade.plusHours(1), new BigDecimal("1.00"), 10,
                inicioAtividade.minusDays(2), inicioAtividade.minusDays(1), eventoAntes));

        mvc.perform(post("/organizador/eventos/{id}", eventoId).with(autenticado()).with(csrf())
                        .param("titulo", "Evento teste")
                        .param("descricao", "Descrição")
                        .param("local", "Auditório")
                        .param("dataInicio", "2027-01-10T11:00")
                        .param("dataFim", "2027-01-10T17:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/formulario-evento"))
                .andExpect(content().string(containsString(
                        "O início do evento não pode ser posterior ao início de uma atividade existente.")));

        assertThat(eventos.findById(eventoId).orElseThrow().getDataInicio())
                .isEqualTo(LocalDateTime.of(2027, 1, 10, 8, 0));
    }

    @Test
    void criaAtividadeValidaCapacidadeEListaAtividadeDoEvento() throws Exception {
        Long eventoId = criarEvento();
        mvc.perform(get("/organizador/eventos/{id}/atividades/nova", eventoId).with(autenticado()))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/formulario-atividade"))
                .andExpect(content().string(containsString("name=\"inicioInscricao\"")));

        mvc.perform(post("/organizador/eventos/{id}/atividades", eventoId).with(autenticado()).with(csrf())
                        .param("inicio", "2027-01-10T10:00")
                        .param("fim", "2027-01-10T11:00")
                        .param("inicioInscricao", "2027-01-05T08:00")
                        .param("fimInscricao", "2027-01-09T18:00")
                        .param("cargaHoraria", "1.50")
                        .param("vagas", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/formulario-atividade"))
                .andExpect(content().string(containsString("A quantidade de vagas deve ser positiva.")));

        mvc.perform(post("/organizador/eventos/{id}/atividades", eventoId).with(autenticado()).with(csrf())
                        .param("titulo", "Oficina de teste")
                        .param("tipo", "Oficina livre")
                        .param("inicio", "2027-01-10T10:00")
                        .param("fim", "2027-01-10T11:00")
                        .param("inicioInscricao", "2027-01-05T08:00")
                        .param("fimInscricao", "2027-01-09T18:00")
                        .param("cargaHoraria", "1.50")
                        .param("vagas", "25"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/organizador/eventos/" + eventoId + "/atividades"));

        assertThat(atividades.findByEventoId(eventoId)).singleElement().satisfies(atividade -> {
            assertThat(atividade.getTitulo()).isEqualTo("Oficina de teste");
            assertThat(atividade.getVagas()).isEqualTo(25);
        });
        Atividade atividade = atividades.findByEventoId(eventoId).get(0);
        mvc.perform(get("/organizador/eventos/{eventoId}/atividades/{atividadeId}/editar", eventoId, atividade.getId())
                        .with(autenticado()))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/formulario-atividade"));
        mvc.perform(post("/organizador/eventos/{eventoId}/atividades/{atividadeId}", eventoId, atividade.getId())
                        .with(autenticado()).with(csrf())
                        .param("titulo", "Oficina atualizada")
                        .param("tipo", "Oficina livre")
                        .param("inicio", "2027-01-10T10:00")
                        .param("fim", "2027-01-10T11:00")
                        .param("inicioInscricao", "2027-01-05T08:00")
                        .param("fimInscricao", "2027-01-09T18:00")
                        .param("cargaHoraria", "1.50")
                        .param("vagas", "25"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("mensagemSucesso", "Atividade atualizada com sucesso."));
        assertThat(atividades.findById(atividade.getId()).orElseThrow().getTitulo()).isEqualTo("Oficina atualizada");
        mvc.perform(get("/organizador/eventos/{id}/atividades", eventoId).with(autenticado()))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/atividades"))
                .andExpect(content().string(containsString("Oficina atualizada")));
        mvc.perform(post("/organizador/eventos/{eventoId}/atividades/{atividadeId}/excluir", eventoId, atividade.getId())
                        .with(autenticado()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(atividades.findById(atividade.getId())).isEmpty();
    }

    @Test
    void impedeReduzirVagasAbaixoDasInscricoesAtivas() throws Exception {
        Long eventoId = criarEvento();
        var evento = eventos.findById(eventoId).orElseThrow();
        LocalDateTime inicio = evento.getDataInicio().plusHours(1);
        Atividade atividade = atividades.save(new Atividade("Atividade", "Oficina", null,
                inicio, inicio.plusHours(1), new BigDecimal("1.00"), 10,
                inicio.minusDays(2), inicio.minusDays(1), evento));
        for (int i = 1; i <= 2; i++) {
            Usuario participante = new Usuario("Participante " + i,
                    "participante-capacidade-" + i + "@eventif.test", "hash", true);
            participante.adicionarPerfil(perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow());
            participante = usuarios.save(participante);
            inscricoes.save(new Inscricao(participante, atividade, LocalDateTime.now()));
        }

        mvc.perform(post("/organizador/eventos/{eventoId}/atividades/{atividadeId}", eventoId, atividade.getId())
                        .with(autenticado()).with(csrf())
                        .param("titulo", "Atividade")
                        .param("tipo", "Oficina")
                        .param("inicio", "2027-01-10T09:00")
                        .param("fim", "2027-01-10T10:00")
                        .param("inicioInscricao", "2027-01-08T08:00")
                        .param("fimInscricao", "2027-01-09T18:00")
                        .param("cargaHoraria", "1.00")
                        .param("vagas", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/formulario-atividade"))
                .andExpect(content().string(containsString(
                        "A quantidade de vagas não pode ser menor que o número de inscrições ativas (2).")));
        assertThat(atividades.findById(atividade.getId()).orElseThrow().getVagas()).isEqualTo(10);
    }

    @Test
    void naoPermiteAlterarEventoDeOutroOrganizador() throws Exception {
        Long eventoId = criarEvento();
        Usuario outro = new Usuario("Outro organizador", "outro-organizador@eventif.test", "hash", true);
        outro.adicionarPerfil(perfis.findByNome(Perfil.ORGANIZADOR).orElseThrow());
        usuarios.save(outro);

        mvc.perform(get("/organizador/eventos/{id}/editar", eventoId)
                        .with(user("outro-organizador@eventif.test").roles("ORGANIZADOR")))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluirEventoExcluiAtividadesAssociadas() throws Exception {
        Long eventoId = criarEvento();
        var evento = eventos.findById(eventoId).orElseThrow();
        LocalDateTime inicio = evento.getDataInicio().plusHours(1);
        atividades.save(new Atividade("Atividade", "Oficina", null, inicio, inicio.plusHours(1),
                new BigDecimal("1.00"), 10, inicio.minusDays(2), inicio.minusDays(1), evento));
        Atividade atividade = atividades.findByEventoId(eventoId).get(0);
        Usuario participante = new Usuario("Participante", "participante-exclusao@eventif.test", "hash", true);
        participante.adicionarPerfil(perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow());
        participante = usuarios.save(participante);
        inscricoes.save(new Inscricao(participante, atividade, LocalDateTime.now()));

        mvc.perform(post("/organizador/eventos/{id}/excluir", eventoId).with(autenticado()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(eventos.findById(eventoId)).isEmpty();
        assertThat(atividades.findByEventoId(eventoId)).isEmpty();
        assertThat(inscricoes.count()).isZero();
    }

    private Long criarEvento() {
        Usuario organizador = usuarios.findByEmail(EMAIL).orElseThrow();
        LocalDateTime inicio = LocalDateTime.of(2027, 1, 10, 8, 0);
        return eventos.save(new br.edu.eventif.entity.Evento("Evento teste", "Descrição", "Auditório",
                inicio, inicio.plusHours(9), null, organizador)).getId();
    }

    private org.springframework.test.web.servlet.ResultActions acao(Long eventoId, String acao) throws Exception {
        return mvc.perform(post("/organizador/eventos/{id}/acao", eventoId)
                .with(autenticado()).with(csrf()).param("acao", acao));
    }

    private UserRequestPostProcessor autenticado() {
        return user(EMAIL).roles("ORGANIZADOR");
    }
}
