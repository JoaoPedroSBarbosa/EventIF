package br.edu.eventif.controller;

import java.security.Principal;
import java.util.Set;

import br.edu.eventif.exception.AtividadeNaoEncontradaException;
import br.edu.eventif.exception.EventoNaoEncontradoException;
import br.edu.eventif.exception.AcessoNegadoEventoException;
import br.edu.eventif.exception.RegraEventoException;
import br.edu.eventif.service.PresencaOrganizadorService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizador/eventos/{eventoId}/atividades/{atividadeId}")
public class OrganizadorPresencaController {

    private final PresencaOrganizadorService presencas;

    public OrganizadorPresencaController(PresencaOrganizadorService presencas) {
        this.presencas = presencas;
    }

    @GetMapping("/inscritos")
    public String listar(@PathVariable Long eventoId, @PathVariable Long atividadeId,
            Principal principal, Model model) {
        try {
            model.addAttribute("inscritos", presencas.listarInscritos(eventoId, atividadeId, principal.getName()));
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException | AtividadeNaoEncontradaException exception) {
            throw naoEncontrado(exception);
        } catch (RegraEventoException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage(), exception);
        }
        model.addAttribute("eventoId", eventoId);
        model.addAttribute("atividadeId", atividadeId);
        return "organizador/inscritos-presenca";
    }

    @PostMapping("/presencas")
    public String salvar(@PathVariable Long eventoId, @PathVariable Long atividadeId,
            @RequestParam(required = false) Set<Long> inscricoesPresentes,
            Principal principal, RedirectAttributes redirect) {
        try {
            presencas.salvarPresencas(eventoId, atividadeId, principal.getName(), inscricoesPresentes);
            redirect.addFlashAttribute("mensagemSucesso", "Presenças atualizadas com sucesso.");
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException | AtividadeNaoEncontradaException exception) {
            throw naoEncontrado(exception);
        } catch (RegraEventoException exception) {
            redirect.addFlashAttribute("mensagemErro", exception.getMessage());
        }
        return "redirect:/organizador/eventos/" + eventoId + "/atividades/" + atividadeId + "/inscritos";
    }

    private ResponseStatusException naoEncontrado(RuntimeException causa) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, causa.getMessage(), causa);
    }
}
