package br.edu.eventif.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.edu.eventif.dto.CertificadoView;
import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.entity.Inscricao;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.exception.EventoNaoEncontradoException;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@Import(CertificadoService.class)
class CertificadoServiceIntegrationTest {

    private static final LocalDateTime INICIO = LocalDateTime.of(2027, 1, 10, 10, 0);

    @Autowired private CertificadoService certificados;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private EventoRepository eventos;
    @Autowired private AtividadeRepository atividades;
    @Autowired private InscricaoRepository inscricoes;

    private Usuario participante;
    private Usuario outroParticipante;
    private Usuario organizador;
    private Evento evento;

    @BeforeEach
    void prepararDados() {
        participante = usuarios.save(new Usuario("Participante", "participante@eventif.test", "hash", true));
        outroParticipante = usuarios.save(new Usuario("Outro participante", "outro@eventif.test", "hash", true));
        organizador = usuarios.save(new Usuario("Organizador", "organizador@eventif.test", "hash", true));
        evento = criarEvento();
    }

    @Test
    void apresentaOsDadosDoCertificadoComUmaAtividade() {
        inscrever(participante, evento, "1.50").setPresente(true);

        CertificadoView certificado = certificados.consultar(evento.getId(), participante::getEmail);

        assertThat(certificado).isEqualTo(new CertificadoView(
                participante.getNome(), evento.getTitulo(), new BigDecimal("1.50")));
    }

    @Test
    void somaSomenteAsPresencasValidasDoParticipanteNoEvento() {
        inscrever(participante, evento, "1.25").setPresente(true);
        inscrever(participante, evento, "2.50").setPresente(true);
        inscrever(participante, evento, "4.00");
        inscreverCanceladaComPresencaAnterior("3.00");
        inscrever(outroParticipante, evento, "5.00").setPresente(true);
        inscrever(participante, criarEvento(), "6.00").setPresente(true);

        CertificadoView certificado = certificados.consultar(evento.getId(), participante::getEmail);

        assertThat(certificado.cargaHorariaTotal()).isEqualTo(new BigDecimal("3.75"));
    }

    @ParameterizedTest
    @EnumSource(value = StatusEvento.class, names = "ENCERRADO", mode = EnumSource.Mode.EXCLUDE)
    void recusaEventoForaDoEstadoEncerrado(StatusEvento status) {
        evento.setStatus(status);
        inscrever(participante, evento, "1.00").setPresente(true);

        verificarCertificadoIndisponivel(evento.getId());
    }

    @Test
    void recusaParticipanteSemPresencaRegistrada() {
        inscrever(participante, evento, "1.00");

        verificarCertificadoIndisponivel(evento.getId());
    }

    @Test
    void recusaInscricaoCanceladaComPresencaAnterior() {
        inscreverCanceladaComPresencaAnterior("1.00");

        verificarCertificadoIndisponivel(evento.getId());
    }

    @Test
    void recusaParticipanteSemInscricaoNoEventoMesmoComPresencaDeOutraPessoa() {
        inscrever(outroParticipante, evento, "1.00").setPresente(true);

        verificarCertificadoIndisponivel(evento.getId());
    }

    @Test
    void usaAExcecaoDeEventoNaoEncontradoParaEventoInexistente() {
        verificarCertificadoIndisponivel(Long.MAX_VALUE);
    }

    @Test
    void reinscricaoNaoReaproveitaPresencaAnterior() {
        Inscricao inscricao = inscrever(participante, evento, "1.00");
        inscricao.setPresente(true);
        inscricao.cancelar();
        inscricao.reativar(INICIO.plusMinutes(5));

        verificarCertificadoIndisponivel(evento.getId());
    }

    @Test
    void reavaliaElegibilidadeEmUmaNovaConsulta() {
        inscrever(participante, evento, "1.00").setPresente(true);
        assertThat(certificados.consultar(evento.getId(), participante::getEmail)).isNotNull();

        evento.setStatus(StatusEvento.PUBLICADO);

        verificarCertificadoIndisponivel(evento.getId());
    }

    private Evento criarEvento() {
        Evento novoEvento = new Evento("Evento de teste", "Descrição", "Local",
                INICIO, INICIO.plusHours(8), null, organizador);
        novoEvento.setStatus(StatusEvento.ENCERRADO);
        return eventos.save(novoEvento);
    }

    private Inscricao inscrever(Usuario usuario, Evento eventoAlvo, String cargaHoraria) {
        Atividade atividade = atividades.save(new Atividade("Oficina", br.edu.eventif.enums.TipoAtividade.OFICINA, null,
                INICIO, INICIO.plusHours(6), new BigDecimal(cargaHoraria), 10,
                INICIO.minusDays(1), INICIO, eventoAlvo));
        return inscricoes.save(new Inscricao(usuario, atividade, INICIO));
    }

    private void inscreverCanceladaComPresencaAnterior(String cargaHoraria) {
        Inscricao inscricao = inscrever(participante, evento, cargaHoraria);
        inscricao.cancelar();
        // Simula um registro cancelado que ainda conserva o indicador de presença.
        inscricao.setPresente(true);
    }

    private void verificarCertificadoIndisponivel(Long eventoId) {
        assertThatThrownBy(() -> certificados.consultar(eventoId, participante::getEmail))
                .isInstanceOf(EventoNaoEncontradoException.class)
                .hasMessage("Evento não encontrado: " + eventoId);
    }
}
