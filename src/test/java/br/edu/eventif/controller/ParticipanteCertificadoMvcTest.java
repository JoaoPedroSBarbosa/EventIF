package br.edu.eventif.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.edu.eventif.dto.CertificadoView;
import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.entity.Inscricao;
import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-certificado-mvc;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin-certificado@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ParticipanteCertificadoMvcTest {

    private static final String ROTA = "/participante/eventos/{eventoId}/certificado";
    private static final String SENHA = "senha-participante-ficticia";
    private static final LocalDateTime INICIO = LocalDateTime.of(2027, 1, 10, 10, 0);

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private PerfilRepository perfis;
    @Autowired private EventoRepository eventos;
    @Autowired private AtividadeRepository atividades;
    @Autowired private InscricaoRepository inscricoes;
    @Autowired private PasswordEncoder encoder;

    private Usuario participante;
    private Usuario outroParticipante;
    private Usuario organizador;
    private Evento evento;
    private Atividade atividade;

    @BeforeEach
    void prepararDados() {
        participante = new Usuario("Participante", "participante-certificado@eventif.test",
                encoder.encode(SENHA), true);
        participante.adicionarPerfil(perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow());
        participante = usuarios.save(participante);
        outroParticipante = usuarios.save(new Usuario("Outra pessoa", "outro-certificado@eventif.test", "hash", true));
        organizador = usuarios.findByEmail("admin-certificado@eventif.test").orElseThrow();
        evento = criarEvento("Evento de certificado");
        atividade = criarAtividade(evento, "1.50");
    }

    @Test
    void participanteElegivelAcessaAViewComOsDadosDoCertificado() throws Exception {
        inscrever(participante, atividade, true);

        mvc.perform(get(ROTA, evento.getId()).with(user(participante.getEmail()).roles("PARTICIPANTE")))
                .andExpect(status().isOk())
                .andExpect(view().name("participante/certificado"))
                .andExpect(model().attribute("certificado", new CertificadoView(
                        participante.getNome(), evento.getTitulo(), new BigDecimal("1.50"))))
                .andExpect(content().string(containsString(">" + participante.getNome() + "</h2>")))
                .andExpect(content().string(containsString("<strong>" + evento.getTitulo() + "</strong>")))
                .andExpect(content().string(containsString("<strong>1,50</strong> horas")))
                .andExpect(content().string(not(containsString("Nome do Participante"))))
                .andExpect(content().string(not(containsString("XX horas"))));
    }

    @Test
    void visitanteERedirecionadoParaLogin() throws Exception {
        mvc.perform(get(ROTA, evento.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void usuarioSemPerfilParticipanteRecebeProibidoMesmoComPresenca() throws Exception {
        inscrever(participante, atividade, true);

        mvc.perform(get(ROTA, evento.getId()).with(user(participante.getEmail()).roles("ORGANIZADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void eventoInexistenteRetornaNaoEncontradoGenerico() throws Exception {
        esperarNaoEncontrado(mvc.perform(get(ROTA, Long.MAX_VALUE)
                .with(user(participante.getEmail()).roles("PARTICIPANTE"))));
    }

    @Test
    void eventoNaoEncerradoRetornaNaoEncontradoGenericoMesmoComPresenca() throws Exception {
        inscrever(participante, atividade, true);
        evento.setStatus(StatusEvento.PUBLICADO);

        esperarNaoEncontrado(mvc.perform(get(ROTA, evento.getId())
                .with(user(participante.getEmail()).roles("PARTICIPANTE"))));
    }

    @Test
    void inscricaoSemPresencaRetornaNaoEncontradoGenerico() throws Exception {
        inscrever(participante, atividade, false);

        esperarNaoEncontrado(mvc.perform(get(ROTA, evento.getId())
                .with(user(participante.getEmail()).roles("PARTICIPANTE"))));
    }

    @Test
    void trocarEventoNaUrlNaoRetornaCertificadoDeOutroParticipante() throws Exception {
        inscrever(participante, atividade, true);
        Evento outroEvento = criarEvento("Outro evento");
        inscrever(outroParticipante, criarAtividade(outroEvento, "2.00"), true);

        mvc.perform(get(ROTA, evento.getId()).with(user(participante.getEmail()).roles("PARTICIPANTE")))
                .andExpect(status().isOk());
        esperarNaoEncontrado(mvc.perform(get(ROTA, outroEvento.getId())
                .with(user(participante.getEmail()).roles("PARTICIPANTE"))));
    }

    @Test
    void usaIdentidadeDaSessaoMesmoComParametrosDeOutroUsuario() throws Exception {
        inscrever(participante, atividade, true);
        inscrever(outroParticipante, criarAtividade(evento, "2.00"), true);

        var login = mvc.perform(post("/login").with(csrf())
                        .param("email", participante.getEmail()).param("password", SENHA))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername(participante.getEmail()))
                .andReturn();
        MockHttpSession sessao = (MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(get(ROTA, evento.getId()).session(sessao)
                        .param("usuarioId", outroParticipante.getId().toString())
                        .param("email", outroParticipante.getEmail()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("certificado", new CertificadoView(
                        participante.getNome(), evento.getTitulo(), new BigDecimal("1.50"))));
    }

    private Evento criarEvento(String titulo) {
        Evento novoEvento = new Evento(titulo, "Descrição", "Local", INICIO, INICIO.plusHours(8), null, organizador);
        novoEvento.setStatus(StatusEvento.EVENTO_ENCERRADO);
        return eventos.save(novoEvento);
    }

    private Atividade criarAtividade(Evento evento, String cargaHoraria) {
        return atividades.save(new Atividade("Oficina", "Oficina", null, INICIO, INICIO.plusHours(2),
                new BigDecimal(cargaHoraria), 10, INICIO.minusDays(1), INICIO, evento));
    }

    private void inscrever(Usuario usuario, Atividade atividade, boolean presente) {
        Inscricao inscricao = new Inscricao(usuario, atividade, INICIO);
        inscricao.setPresente(presente);
        inscricoes.save(inscricao);
    }

    private void esperarNaoEncontrado(ResultActions resultado) throws Exception {
        resultado.andExpect(status().isNotFound())
                .andExpect(content().string(""))
                .andExpect(resposta -> {
                    assertThat(resposta.getResponse().getErrorMessage()).isNull();
                    assertThat(resposta.getModelAndView()).isNull();
                });
    }
}
