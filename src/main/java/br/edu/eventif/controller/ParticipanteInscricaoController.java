package br.edu.eventif.controller;

import java.security.Principal;

import br.edu.eventif.exception.AtividadeNaoEncontradaException;
import br.edu.eventif.exception.RegraEventoException;
import br.edu.eventif.service.InscricaoService;
import br.edu.eventif.service.ParticipanteInscricaoService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/participante")
public class ParticipanteInscricaoController {

    private final InscricaoService inscricoes;
    private final ParticipanteInscricaoService inscricoesParticipante;

    public ParticipanteInscricaoController(InscricaoService inscricoes,
            ParticipanteInscricaoService inscricoesParticipante) {
        this.inscricoes = inscricoes;
        this.inscricoesParticipante = inscricoesParticipante;
    }

    @GetMapping("/minhas-inscricoes")
    public String minhasInscricoes(Principal principal, Model model) {
        String emailParticipante = principal.getName();
        model.addAttribute("inscricoes", inscricoesParticipante.listarInscricoes(emailParticipante));
        model.addAttribute("eventosComCertificado", inscricoesParticipante.listarEventosComCertificado(emailParticipante));
        return "participante/minhas-inscricoes";
    }

    @PostMapping("/eventos/{eventoId}/atividades/{atividadeId}/inscricao")
    public String inscrever(@PathVariable Long eventoId, @PathVariable Long atividadeId,
            Principal principal, RedirectAttributes redirect) {
        try {
            inscricoes.inscrever(eventoId, atividadeId, principal.getName());
            redirect.addFlashAttribute("mensagemSucesso", "Inscrição realizada com sucesso.");
        } catch (AtividadeNaoEncontradaException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        } catch (RegraEventoException exception) {
            redirect.addFlashAttribute("mensagemErro", exception.getMessage());
        }
        return "redirect:/eventos/" + eventoId;
    }

    @PostMapping("/atividades/{atividadeId}/inscricao/cancelar")
    public String cancelar(@PathVariable Long atividadeId, Principal principal, RedirectAttributes redirect) {
        try {
            inscricoes.cancelar(atividadeId, principal.getName());
            redirect.addFlashAttribute("mensagemSucesso", "Inscrição cancelada com sucesso.");
        } catch (AtividadeNaoEncontradaException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        } catch (RegraEventoException exception) {
            redirect.addFlashAttribute("mensagemErro", exception.getMessage());
        }
        return "redirect:/participante/minhas-inscricoes";
    }
}
