package br.edu.eventif.service;

import java.security.Principal;

import br.edu.eventif.dto.CertificadoView;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.enums.StatusInscricao;
import br.edu.eventif.exception.EventoNaoEncontradoException;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.util.EmailNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CertificadoService {

    private final InscricaoRepository inscricoes;

    public CertificadoService(InscricaoRepository inscricoes) {
        this.inscricoes = inscricoes;
    }

    public CertificadoView consultar(Long eventoId, Principal principal) {
        String emailParticipante = EmailNormalizer.normalize(principal.getName());

        return inscricoes.consultarCertificado(eventoId, emailParticipante,
                StatusEvento.EVENTO_ENCERRADO, StatusInscricao.ATIVA)
                .orElseThrow(() -> new EventoNaoEncontradoException(eventoId));
    }
}
