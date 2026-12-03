package br.edu.eventif.service;

import java.time.Clock;
import java.time.LocalDateTime;

import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Inscricao;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.enums.StatusInscricao;
import br.edu.eventif.exception.AtividadeNaoEncontradaException;
import br.edu.eventif.exception.RegraEventoException;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import br.edu.eventif.util.EmailNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InscricaoService {

    private final AtividadeRepository atividades;
    private final InscricaoRepository inscricoes;
    private final UsuarioRepository usuarios;
    private final Clock clock;

    public InscricaoService(AtividadeRepository atividades, InscricaoRepository inscricoes,
            UsuarioRepository usuarios, Clock clock) {
        this.atividades = atividades;
        this.inscricoes = inscricoes;
        this.usuarios = usuarios;
        this.clock = clock;
    }

    @Transactional
    public void inscrever(Long eventoId, Long atividadeId, String emailParticipante) {
        Atividade atividade = buscarAtividadeBloqueada(atividadeId);
        if (!atividade.getEvento().getId().equals(eventoId)) {
            throw new AtividadeNaoEncontradaException(atividadeId);
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        validarDisponibilidade(atividade, agora);

        Usuario participante = buscarParticipante(emailParticipante);
        Inscricao existente = inscricoes.findByUsuarioIdAndAtividadeId(participante.getId(), atividadeId)
                .orElse(null);
        if (existente != null && existente.getStatus() == StatusInscricao.ATIVA) {
            throw new RegraEventoException(null, "Você já está inscrito nesta atividade.");
        }

        long ativos = inscricoes.countByAtividadeIdAndStatus(atividadeId, StatusInscricao.ATIVA);
        if (ativos >= atividade.getVagas()) {
            throw new RegraEventoException(null, "Não há vagas disponíveis nesta atividade.");
        }

        if (existente == null) {
            inscricoes.save(new Inscricao(participante, atividade, agora));
        } else {
            existente.reativar(agora);
        }
    }

    @Transactional
    public void cancelar(Long atividadeId, String emailParticipante) {
        Atividade atividade = buscarAtividadeBloqueada(atividadeId);
        if (atividade.getEvento().getStatus() == StatusEvento.EVENTO_ENCERRADO) {
            throw new RegraEventoException(null, "Não é possível cancelar após o encerramento do evento.");
        }

        Usuario participante = buscarParticipante(emailParticipante);
        Inscricao inscricao = inscricoes.findByUsuarioIdAndAtividadeId(participante.getId(), atividadeId)
                .orElseThrow(() -> new RegraEventoException(null, "Você não possui inscrição nesta atividade."));
        if (inscricao.getStatus() != StatusInscricao.ATIVA) {
            throw new RegraEventoException(null, "Esta inscrição já está cancelada.");
        }
        inscricao.cancelar();
    }

    private Atividade buscarAtividadeBloqueada(Long atividadeId) {
        return atividades.buscarPorIdParaAlteracao(atividadeId)
                .orElseThrow(() -> new AtividadeNaoEncontradaException(atividadeId));
    }

    private void validarDisponibilidade(Atividade atividade, LocalDateTime agora) {
        if (atividade.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraEventoException(null, "As inscrições estão disponíveis somente para eventos publicados.");
        }
        if (agora.isBefore(atividade.getInicioInscricao()) || agora.isAfter(atividade.getFimInscricao())) {
            throw new RegraEventoException(null, "O período de inscrição desta atividade está encerrado ou ainda não começou.");
        }
    }

    private Usuario buscarParticipante(String email) {
        return usuarios.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new IllegalStateException("Participante autenticado não encontrado."));
    }
}
