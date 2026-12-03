package br.edu.eventif.service;

import java.util.List;
import java.util.Set;

import br.edu.eventif.dto.InscritoPresencaView;
import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.entity.Inscricao;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.enums.StatusInscricao;
import br.edu.eventif.exception.AtividadeNaoEncontradaException;
import br.edu.eventif.exception.EventoNaoEncontradoException;
import br.edu.eventif.exception.RegraEventoException;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import br.edu.eventif.util.EmailNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PresencaOrganizadorService {

    private final EventoRepository eventos;
    private final AtividadeRepository atividades;
    private final InscricaoRepository inscricoes;
    private final UsuarioRepository usuarios;

    public PresencaOrganizadorService(EventoRepository eventos, AtividadeRepository atividades,
            InscricaoRepository inscricoes, UsuarioRepository usuarios) {
        this.eventos = eventos;
        this.atividades = atividades;
        this.inscricoes = inscricoes;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<InscritoPresencaView> listarInscritos(Long eventoId, Long atividadeId, String emailOrganizador) {
        validarAtividadeDoOrganizador(eventoId, atividadeId, emailOrganizador);
        return inscricoes.listarPorAtividadeEStatus(atividadeId, StatusInscricao.ATIVA).stream()
                .map(inscricao -> new InscritoPresencaView(inscricao.getId(), inscricao.getUsuario().getNome(),
                        inscricao.isPresente()))
                .toList();
    }

    @Transactional
    public void salvarPresencas(Long eventoId, Long atividadeId, String emailOrganizador,
            Set<Long> inscricoesPresentes) {
        validarAtividadeDoOrganizador(eventoId, atividadeId, emailOrganizador);
        List<Inscricao> ativas = inscricoes.listarPorAtividadeEStatus(atividadeId, StatusInscricao.ATIVA);
        Set<Long> presentes = inscricoesPresentes == null ? Set.of() : Set.copyOf(inscricoesPresentes);
        boolean idsInvalidos = presentes.stream().anyMatch(id -> ativas.stream()
                .noneMatch(inscricao -> inscricao.getId().equals(id)));
        if (idsInvalidos) {
            throw new RegraEventoException(null, "A lista contém inscrições que não pertencem à atividade.");
        }
        ativas.forEach(inscricao -> inscricao.setPresente(presentes.contains(inscricao.getId())));
    }

    private Atividade validarAtividadeDoOrganizador(Long eventoId, Long atividadeId, String emailOrganizador) {
        Usuario organizador = usuarios.findByEmail(EmailNormalizer.normalize(emailOrganizador))
                .orElseThrow(() -> new EventoNaoEncontradoException(eventoId));
        Evento evento = eventos.findByIdAndOrganizadorId(eventoId, organizador.getId())
                .orElseThrow(() -> new EventoNaoEncontradoException(eventoId));
        Atividade atividade = atividades.findById(atividadeId)
                .filter(item -> item.getEvento().getId().equals(evento.getId()))
                .orElseThrow(() -> new AtividadeNaoEncontradaException(atividadeId));
        if (evento.getStatus() != StatusEvento.EVENTO_INICIADO) {
            throw new RegraEventoException(null, "A presença só pode ser consultada ou marcada enquanto o evento estiver iniciado.");
        }
        return atividade;
    }
}
