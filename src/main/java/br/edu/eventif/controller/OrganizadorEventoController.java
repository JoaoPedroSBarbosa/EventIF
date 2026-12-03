package br.edu.eventif.controller;

import java.security.Principal;

import br.edu.eventif.dto.EventoForm;
import br.edu.eventif.enums.AcaoEvento;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizador/eventos")
public class OrganizadorEventoController {

    private final EventoOrganizadorService eventos;

    public OrganizadorEventoController(EventoOrganizadorService eventos) {
        this.eventos = eventos;
    }

    @GetMapping
    public String listar(Principal principal, Model model) {
        model.addAttribute("eventos", eventos.listarEventos(principal.getName()));
        return "organizador/meus-eventos";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        prepararFormulario(model, new EventoForm(), null);
        return "organizador/formulario-evento";
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute("eventoForm") EventoForm formulario, BindingResult erros,
            Principal principal, Model model, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            prepararFormulario(model, formulario, null);
            return "organizador/formulario-evento";
        }
        try {
            eventos.criarEvento(principal.getName(), formulario);
        } catch (RegraEventoException exception) {
            adicionarErro(erros, exception);
            prepararFormulario(model, formulario, null);
            return "organizador/formulario-evento";
        }
        redirect.addFlashAttribute("mensagemSucesso", "Evento criado como rascunho.");
        return "redirect:/organizador/eventos";
    }

    @GetMapping("/{eventoId}/editar")
    public String editar(@PathVariable Long eventoId, Principal principal, Model model) {
        try {
            prepararFormulario(model, eventos.buscarEventoParaEdicao(eventoId, principal.getName()), eventoId);
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw naoEncontrado(exception);
        }
        return "organizador/formulario-evento";
    }

    @PostMapping("/{eventoId}")
    public String atualizar(@PathVariable Long eventoId,
            @Valid @ModelAttribute("eventoForm") EventoForm formulario, BindingResult erros,
            Principal principal, Model model, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            prepararFormulario(model, formulario, eventoId);
            return "organizador/formulario-evento";
        }
        try {
            eventos.atualizarEvento(eventoId, principal.getName(), formulario);
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw naoEncontrado(exception);
        } catch (RegraEventoException exception) {
            adicionarErro(erros, exception);
            prepararFormulario(model, formulario, eventoId);
            return "organizador/formulario-evento";
        }
        redirect.addFlashAttribute("mensagemSucesso", "Evento atualizado com sucesso.");
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/{eventoId}/excluir")
    public String excluir(@PathVariable Long eventoId, Principal principal, RedirectAttributes redirect) {
        try {
            eventos.excluirEvento(eventoId, principal.getName());
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw naoEncontrado(exception);
        }
        redirect.addFlashAttribute("mensagemSucesso", "Evento, atividades e inscrições associadas excluídos com sucesso.");
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/{eventoId}/acao")
    public String executarAcao(@PathVariable Long eventoId, @RequestParam AcaoEvento acao,
            Principal principal, RedirectAttributes redirect) {
        try {
            eventos.executarAcao(eventoId, principal.getName(), acao);
        } catch (AcessoNegadoEventoException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage(), exception);
        } catch (EventoNaoEncontradoException exception) {
            throw naoEncontrado(exception);
        } catch (RegraEventoException exception) {
            redirect.addFlashAttribute("mensagemErro", exception.getMessage());
            return "redirect:/organizador/eventos";
        }
        redirect.addFlashAttribute("mensagemSucesso", mensagemAcao(acao));
        return "redirect:/organizador/eventos";
    }

    private void prepararFormulario(Model model, EventoForm formulario, Long eventoId) {
        model.addAttribute("eventoForm", formulario);
        model.addAttribute("eventoId", eventoId);
        model.addAttribute("categorias", eventos.listarCategorias());
    }

    private void adicionarErro(BindingResult erros, RegraEventoException exception) {
        if (exception.getCampo() == null) {
            erros.reject(exception.getMessage());
        } else {
            erros.rejectValue(exception.getCampo(), "regra", exception.getMessage());
        }
    }

    private String mensagemAcao(AcaoEvento acao) {
        return switch (acao) {
            case PUBLICAR -> "Evento publicado com sucesso.";
            case ENCERRAR -> "Evento encerrado com sucesso.";
            case DESPUBLICAR -> "Evento movido para rascunho com sucesso.";
            case REABRIR -> "Evento reaberto e publicado com sucesso.";
        };
    }

    private ResponseStatusException naoEncontrado(EventoNaoEncontradoException causa) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, causa.getMessage(), causa);
    }
}
