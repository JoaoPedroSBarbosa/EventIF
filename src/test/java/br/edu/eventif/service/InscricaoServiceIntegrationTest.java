package br.edu.eventif.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.entity.Inscricao;
import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.enums.StatusInscricao;
import br.edu.eventif.exception.RegraEventoException;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-inscricao-service;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin-inscricao@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@ActiveProfiles("test")
@Import(InscricaoServiceIntegrationTest.ClockTestConfig.class)
@AutoConfigureMockMvc
@Transactional
class InscricaoServiceIntegrationTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2027, 1, 10, 10, 0);

    @Autowired private InscricaoService inscricaoService;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private PerfilRepository perfis;
    @Autowired private EventoRepository eventos;
    @Autowired private AtividadeRepository atividades;
    @Autowired private InscricaoRepository inscricoes;
    @Autowired private MockMvc mvc;

    private Usuario participante;
    private Evento evento;
    private Atividade atividade;

    @BeforeEach
    void prepararDados() {
        participante = new Usuario("Participante teste", "participante-inscricao@eventif.test", "hash", true);
        participante.adicionarPerfil(perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow());
        participante = usuarios.save(participante);

        Usuario organizador = usuarios.findByEmail("admin-inscricao@eventif.test").orElseThrow();
        evento = new Evento("Evento de inscrição", "Descrição", "Local",
                AGORA.minusHours(2), AGORA.plusHours(3), null, organizador);
        evento.setStatus(StatusEvento.PUBLICADO);
        evento = eventos.save(evento);
        atividade = new Atividade("Atividade de inscrição", br.edu.eventif.enums.TipoAtividade.OFICINA, null,
                AGORA.plusMinutes(30), AGORA.plusHours(1), new BigDecimal("1.00"), 2,
                AGORA, AGORA, evento);
        atividade = atividades.save(atividade);
    }

    @Test
    void aceitaInscricaoNosInstantesLimiteEImpedeDuplicidade() {
        inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail());

        assertThat(inscricoes.findByUsuarioIdAndAtividadeId(participante.getId(), atividade.getId()))
                .get().satisfies(inscricao -> {
                    assertThat(inscricao.getStatus()).isEqualTo(StatusInscricao.ATIVA);
                    assertThat(inscricao.getDataHora()).isEqualTo(AGORA);
                    assertThat(inscricao.isPresente()).isFalse();
                });

        assertThatThrownBy(() -> inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail()))
                .isInstanceOf(RegraEventoException.class)
                .hasMessageContaining("já está inscrito");
    }

    @Test
    void participantePodeSeInscreverPelaRotaComCsrf() throws Exception {
        mvc.perform(post("/participante/eventos/{eventoId}/atividades/{atividadeId}/inscricao",
                        evento.getId(), atividade.getId())
                        .with(user(participante.getEmail()).roles("PARTICIPANTE"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/eventos/" + evento.getId()))
                .andExpect(flash().attribute("mensagemSucesso", "Inscrição realizada com sucesso."));

        assertThat(inscricoes.countByAtividadeIdAndStatus(atividade.getId(), StatusInscricao.ATIVA)).isEqualTo(1);
    }

    @Test
    void rotaDeInscricaoExigePerfilParticipante() throws Exception {
        mvc.perform(post("/participante/eventos/{eventoId}/atividades/{atividadeId}/inscricao",
                        evento.getId(), atividade.getId())
                        .with(user("organizador@eventif.test").roles("ORGANIZADOR"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
        assertThat(inscricoes.count()).isZero();
    }

    @Test
    void participanteConsultaEEnxergaInscricaoCanceladaNaPropriaPagina() throws Exception {
        inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail());
        mvc.perform(get("/participante/minhas-inscricoes")
                        .with(user(participante.getEmail()).roles("PARTICIPANTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Evento de inscrição")))
                .andExpect(content().string(containsString("Status do evento")))
                .andExpect(content().string(containsString("PUBLICADO")))
                .andExpect(content().string(containsString("/participante/eventos/" + evento.getId())))
                .andExpect(content().string(containsString("Atividade de inscrição")))
                .andExpect(content().string(containsString("Cancelar inscrição")));

        mvc.perform(get("/participante/eventos/{id}", evento.getId())
                        .with(user(participante.getEmail()).roles("PARTICIPANTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Detalhes do evento")))
                .andExpect(content().string(containsString("PUBLICADO")));

        mvc.perform(post("/participante/atividades/{atividadeId}/inscricao/cancelar", atividade.getId())
                        .with(user(participante.getEmail()).roles("PARTICIPANTE"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/participante/minhas-inscricoes")
                        .with(user(participante.getEmail()).roles("PARTICIPANTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cancelada")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Cancelar inscrição"))));
    }

    @Test
    void reinscricaoReativaMesmaLinhaELimpaPresenca() {
        inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail());
        Inscricao primeira = inscricoes.findByUsuarioIdAndAtividadeId(participante.getId(), atividade.getId())
                .orElseThrow();
        primeira.setPresente(true);
        inscricaoService.cancelar(atividade.getId(), participante.getEmail());
        assertThat(primeira.getStatus()).isEqualTo(StatusInscricao.CANCELADA);
        assertThat(primeira.isPresente()).isFalse();

        inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail());

        Inscricao reativada = inscricoes.findByUsuarioIdAndAtividadeId(participante.getId(), atividade.getId())
                .orElseThrow();
        assertThat(reativada.getId()).isEqualTo(primeira.getId());
        assertThat(reativada.getStatus()).isEqualTo(StatusInscricao.ATIVA);
        assertThat(reativada.getDataHora()).isEqualTo(AGORA);
        assertThat(reativada.isPresente()).isFalse();
    }

    @Test
    void rejeitaInscricaoQuandoAtividadeCheia() {
        atividade.setVagas(1);
        inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail());
        Usuario outro = criarParticipante("outro-inscricao@eventif.test");

        assertThatThrownBy(() -> inscricaoService.inscrever(evento.getId(), atividade.getId(), outro.getEmail()))
                .isInstanceOf(RegraEventoException.class)
                .hasMessageContaining("Não há vagas disponíveis");
    }

    @Test
    void rejeitaInscricaoForaDoPeriodoOuComEventoNaoPublicado() {
        atividade.setInicioInscricao(AGORA.plusSeconds(1));
        assertThatThrownBy(() -> inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail()))
                .isInstanceOf(RegraEventoException.class)
                .hasMessageContaining("período de inscrição");

        atividade.setInicioInscricao(AGORA);
        evento.setStatus(StatusEvento.RASCUNHO);
        assertThatThrownBy(() -> inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail()))
                .isInstanceOf(RegraEventoException.class)
                .hasMessageContaining("eventos publicados");
    }

    @Test
    void naoPermiteCancelarDepoisDoInicioDaAtividade() {
        inscricaoService.inscrever(evento.getId(), atividade.getId(), participante.getEmail());
        atividade.setInicio(AGORA);

        assertThatThrownBy(() -> inscricaoService.cancelar(atividade.getId(), participante.getEmail()))
                .isInstanceOf(RegraEventoException.class)
                .hasMessageContaining("após o início da atividade");
        assertThat(inscricoes.findByUsuarioIdAndAtividadeId(participante.getId(), atividade.getId()))
                .get().extracting(Inscricao::getStatus).isEqualTo(StatusInscricao.ATIVA);
    }

    private Usuario criarParticipante(String email) {
        Usuario usuario = new Usuario("Outro participante", email, "hash", true);
        usuario.adicionarPerfil(perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow());
        return usuarios.save(usuario);
    }

    @TestConfiguration
    static class ClockTestConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2027-01-10T10:00:00Z"), ZoneId.of("UTC"));
        }
    }
}
