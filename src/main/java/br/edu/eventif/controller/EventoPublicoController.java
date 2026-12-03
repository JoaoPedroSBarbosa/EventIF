package br.edu.eventif.controller;

import br.edu.eventif.service.EventoPublicoService;
import br.edu.eventif.service.ParticipanteInscricaoService;
import java.security.Principal;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class EventoPublicoController {

    private final EventoPublicoService eventos;
    private final ParticipanteInscricaoService inscricoes;

    public EventoPublicoController(EventoPublicoService eventos, ParticipanteInscricaoService inscricoes) {
        this.eventos = eventos;
        this.inscricoes = inscricoes;
    }

    @GetMapping("/eventos/{id}")
    public String detalhes(@PathVariable Long id, Model model, HttpServletResponse response) {
        var evento = eventos.buscarEventoPublicado(id);
        if (evento.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
        model.addAttribute("evento", evento.orElse(null));
        return "eventos/detalhes";
    }

    @GetMapping("/participante/eventos/{id}")
    public String detalhesDeEventoInscrito(@PathVariable Long id, Principal principal, Model model,
            HttpServletResponse response) {
        if (!inscricoes.possuiInscricaoNoEvento(principal.getName(), id)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("evento", null);
        } else {
            model.addAttribute("evento", eventos.buscarDetalhes(id).orElse(null));
            model.addAttribute("visualizacaoParticipante", true);
        }
        return "eventos/detalhes";
    }
}
