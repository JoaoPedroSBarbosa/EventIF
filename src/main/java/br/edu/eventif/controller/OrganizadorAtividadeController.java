package br.edu.eventif.controller;

import java.security.Principal;

import br.edu.eventif.dto.AtividadeForm;
import br.edu.eventif.exception.AtividadeNaoEncontradaException;
import br.edu.eventif.enums.TipoAtividade;
import br.edu.eventif.exception.EventoNaoEncontradoException;
import br.edu.eventif.exception.AcessoNegadoEventoException;
import br.edu.eventif.exception.RegraEventoException;
import br.edu.eventif.service.EventoOrganizadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizador/eventos/{eventoId}/atividades")
public class OrganizadorAtividadeController {

    private final EventoOrganizadorService eventos;

    public OrganizadorAtividadeController(EventoOrganizadorService eventos) {
        this.eventos = eventos;
    }

    @GetMapping
    public String listar(@PathVariable Long eventoId, Principal principal, Model model) {
        try {
            model.addAttribute("atividades", eventos.listarAtividades(eventoId, principal.getName()));
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw eventoNaoEncontrado(exception);
        }
        model.addAttribute("eventoId", eventoId);
        return "organizador/atividades";
    }

    @GetMapping("/nova")
    public String nova(@PathVariable Long eventoId, Principal principal, Model model) {
        prepararFormulario(model, eventoId, new AtividadeForm(), null, principal);
        return "organizador/formulario-atividade";
    }

    @PostMapping
    public String criar(@PathVariable Long eventoId, @Valid @ModelAttribute("atividadeForm") AtividadeForm formulario,
            BindingResult erros, Principal principal, Model model, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            prepararFormulario(model, eventoId, formulario, null, principal);
            return "organizador/formulario-atividade";
        }
        try {
            eventos.criarAtividade(eventoId, principal.getName(), formulario);
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw eventoNaoEncontrado(exception);
        } catch (RegraEventoException exception) {
            adicionarErro(erros, exception);
            prepararFormulario(model, eventoId, formulario, null, principal);
            return "organizador/formulario-atividade";
        }
        redirect.addFlashAttribute("mensagemSucesso", "Atividade criada com sucesso.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    @GetMapping("/{atividadeId}/editar")
    public String editar(@PathVariable Long eventoId, @PathVariable Long atividadeId,
            Principal principal, Model model) {
        try {
            prepararFormulario(model, eventoId,
                    eventos.buscarAtividadeParaEdicao(eventoId, atividadeId, principal.getName()),
                    atividadeId, principal);
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw eventoNaoEncontrado(exception);
        } catch (AtividadeNaoEncontradaException exception) {
            throw atividadeNaoEncontrada(exception);
        }
        return "organizador/formulario-atividade";
    }

    @PostMapping("/{atividadeId}")
    public String atualizar(@PathVariable Long eventoId, @PathVariable Long atividadeId,
            @Valid @ModelAttribute("atividadeForm") AtividadeForm formulario, BindingResult erros,
            Principal principal, Model model, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            prepararFormulario(model, eventoId, formulario, atividadeId, principal);
            return "organizador/formulario-atividade";
        }
        try {
            eventos.atualizarAtividade(eventoId, atividadeId, principal.getName(), formulario);
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw eventoNaoEncontrado(exception);
        } catch (AtividadeNaoEncontradaException exception) {
            throw atividadeNaoEncontrada(exception);
        } catch (RegraEventoException exception) {
            adicionarErro(erros, exception);
            prepararFormulario(model, eventoId, formulario, atividadeId, principal);
            return "organizador/formulario-atividade";
        }
        redirect.addFlashAttribute("mensagemSucesso", "Atividade atualizada com sucesso.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    @PostMapping("/{atividadeId}/excluir")
    public String excluir(@PathVariable Long eventoId, @PathVariable Long atividadeId,
            Principal principal, RedirectAttributes redirect) {
        try {
            eventos.excluirAtividade(eventoId, atividadeId, principal.getName());
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw eventoNaoEncontrado(exception);
        } catch (AtividadeNaoEncontradaException exception) {
            throw atividadeNaoEncontrada(exception);
        }
        redirect.addFlashAttribute("mensagemSucesso", "Atividade e inscrições associadas excluídas com sucesso.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    private void prepararFormulario(Model model, Long eventoId, AtividadeForm formulario,
            Long atividadeId, Principal principal) {
        model.addAttribute("atividadeForm", formulario);
        model.addAttribute("tiposAtividade", TipoAtividade.values());
        model.addAttribute("eventoId", eventoId);
        model.addAttribute("atividadeId", atividadeId);
        try {
            model.addAttribute("atividades", eventos.listarAtividades(eventoId, principal.getName()));
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw eventoNaoEncontrado(exception);
        }
    }

    private void adicionarErro(BindingResult erros, RegraEventoException exception) {
        if (exception.getCampo() == null) {
            erros.reject(exception.getMessage());
        } else {
            erros.rejectValue(exception.getCampo(), "regra", exception.getMessage());
        }
    }

    private ResponseStatusException eventoNaoEncontrado(EventoNaoEncontradoException causa) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, causa.getMessage(), causa);
    }

    private ResponseStatusException atividadeNaoEncontrada(AtividadeNaoEncontradaException causa) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, causa.getMessage(), causa);
    }
}
