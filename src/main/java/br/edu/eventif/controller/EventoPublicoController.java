package br.edu.eventif.controller;

import br.edu.eventif.service.EventoPublicoService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class EventoPublicoController {

    private final EventoPublicoService eventos;

    public EventoPublicoController(EventoPublicoService eventos) {
        this.eventos = eventos;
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
}
