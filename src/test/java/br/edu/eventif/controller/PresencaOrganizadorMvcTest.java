package br.edu.eventif.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-presenca-mvc;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin-presenca@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PresencaOrganizadorMvcTest {

    private static final String EMAIL = "organizador-presenca@eventif.test";

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private PerfilRepository perfis;
    @Autowired private EventoRepository eventos;
    @Autowired private AtividadeRepository atividades;
    @Autowired private InscricaoRepository inscricoes;

    private Long eventoId;
    private Long atividadeId;
    private Long inscricaoPrimeiraId;
    private Long inscricaoSegundaId;

    @BeforeEach
    void preparar() {
        Usuario organizador = new Usuario("Organizador", EMAIL, "hash", true);
        organizador.adicionarPerfil(perfis.findByNome(Perfil.ORGANIZADOR).orElseThrow());
        organizador = usuarios.save(organizador);
        LocalDateTime inicioEvento = LocalDateTime.of(2027, 4, 1, 8, 0);
        Evento evento = new Evento("Evento para presença", "Descrição", "Local", inicioEvento,
                inicioEvento.plusHours(8), null, organizador);
        evento.setStatus(StatusEvento.PUBLICADO);
        eventoId = eventos.save(evento).getId();
        LocalDateTime inicioAtividade = inicioEvento.plusHours(1);
        Atividade atividade = atividades.save(new Atividade("Atividade", br.edu.eventif.enums.TipoAtividade.OFICINA, null,
                inicioAtividade, inicioAtividade.plusHours(1), new BigDecimal("1.00"), 10,
                inicioEvento.minusDays(1), inicioEvento, evento));
        atividadeId = atividade.getId();

        inscricaoPrimeiraId = criarInscricao("primeira-presenca@eventif.test", atividade, "Primeira Pessoa");
        inscricaoSegundaId = criarInscricao("segunda-presenca@eventif.test", atividade, "Segunda Pessoa");
    }

    @Test
    void listaInscricoesAtivasESalvaCheckboxesInclusiveDesmarcados() throws Exception {
        mvc.perform(get(rotaInscritos()).with(autenticado()))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/inscritos-presenca"))
                .andExpect(content().string(containsString("Primeira Pessoa")))
                .andExpect(content().string(containsString("Segunda Pessoa")));

        mvc.perform(post(rotaPresencas()).with(autenticado()).with(csrf())
                        .param("inscricoesPresentes", inscricaoPrimeiraId.toString()))
                .andExpect(status().is3xxRedirection());

        assertThat(inscricoes.findById(inscricaoPrimeiraId).orElseThrow().isPresente()).isTrue();
        assertThat(inscricoes.findById(inscricaoSegundaId).orElseThrow().isPresente()).isFalse();
    }

    @Test
    void naoPermiteConsultarPresencaDeEventoDeOutroOrganizador() throws Exception {
        Usuario outro = new Usuario("Outro organizador", "outro-presenca@eventif.test", "hash", true);
        outro.adicionarPerfil(perfis.findByNome(Perfil.ORGANIZADOR).orElseThrow());
        usuarios.save(outro);
        mvc.perform(get(rotaInscritos())
                        .with(user("outro-presenca@eventif.test").roles("ORGANIZADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void permitePresencaSemEstadoIntermediarioDeEvento() throws Exception {
        eventos.findById(eventoId).orElseThrow().setStatus(StatusEvento.RASCUNHO);
        mvc.perform(get(rotaInscritos()).with(autenticado())).andExpect(status().isOk());
    }

    private Long criarInscricao(String email, Atividade atividade, String nome) {
        Usuario participante = new Usuario(nome, email, "hash", true);
        participante.adicionarPerfil(perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow());
        participante = usuarios.save(participante);
        return inscricoes.save(new Inscricao(participante, atividade, LocalDateTime.now())).getId();
    }

    private String rotaInscritos() {
        return "/organizador/eventos/" + eventoId + "/atividades/" + atividadeId + "/inscritos";
    }

    private String rotaPresencas() {
        return "/organizador/eventos/" + eventoId + "/atividades/" + atividadeId + "/presencas";
    }

    private UserRequestPostProcessor autenticado() {
        return user(EMAIL).roles("ORGANIZADOR");
    }
}
