package br.edu.eventif.service;

import java.time.format.DateTimeFormatter;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import br.edu.eventif.dto.EventoComCertificadoView;
import br.edu.eventif.dto.MinhaInscricaoView;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.enums.StatusInscricao;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import br.edu.eventif.util.EmailNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ParticipanteInscricaoService {

    private static final DateTimeFormatter DATA_FORMATADA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private final Clock clock;
    private final UsuarioRepository usuarios;
    private final InscricaoRepository inscricoes;

    public ParticipanteInscricaoService(UsuarioRepository usuarios, InscricaoRepository inscricoes, Clock clock) {
        this.clock = clock;
        this.usuarios = usuarios;
        this.inscricoes = inscricoes;
    }

    public List<EventoComCertificadoView> listarEventosComCertificado(String emailParticipante) {
        return inscricoes.listarEventosComCertificado(EmailNormalizer.normalize(emailParticipante),
                StatusEvento.ENCERRADO, StatusInscricao.ATIVA);
    }

    public List<MinhaInscricaoView> listarInscricoes(String emailParticipante) {
        Long usuarioId = usuarios.findByEmail(EmailNormalizer.normalize(emailParticipante))
                .orElseThrow(() -> new IllegalStateException("Participante autenticado não encontrado."))
                .getId();
        return inscricoes.listarDoParticipante(usuarioId).stream()
                .map(inscricao -> new MinhaInscricaoView(inscricao.getAtividade().getId(),
                        inscricao.getAtividade().getEvento().getId(),
                        inscricao.getAtividade().getEvento().getTitulo(),
                        inscricao.getAtividade().getEvento().getStatus(),
                        inscricao.getAtividade().getTitulo(),
                        DATA_FORMATADA.format(inscricao.getAtividade().getInicio()),
                        DATA_FORMATADA.format(inscricao.getAtividade().getFim()),
                        inscricao.getStatus(),
                        inscricao.getStatus() == StatusInscricao.ATIVA
                                && LocalDateTime.now(clock).isBefore(inscricao.getAtividade().getInicio()),
                        inscricao.isPresente()))
                .toList();
    }

    public boolean possuiInscricaoNoEvento(String emailParticipante, Long eventoId) {
        Long usuarioId = usuarios.findByEmail(EmailNormalizer.normalize(emailParticipante))
                .orElseThrow(() -> new IllegalStateException("Participante autenticado não encontrado."))
                .getId();
        return inscricoes.participantePossuiInscricaoNoEvento(usuarioId, eventoId);
    }
}
