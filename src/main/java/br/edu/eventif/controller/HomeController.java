package br.edu.eventif.controller;

import br.edu.eventif.dto.EventoPublico;
import br.edu.eventif.service.EventoPublicoService;
import org.springframework.data.domain.Page;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final EventoPublicoService eventos;

    public HomeController(EventoPublicoService eventos) {
        this.eventos = eventos;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "0") Integer page, Model model) {
        Page<EventoPublico> paginaEventos = eventos.listarEventosPublicados(page, categoriaId);
        model.addAttribute("eventos", paginaEventos);
        model.addAttribute("categorias", eventos.listarCategorias());
        model.addAttribute("categoriaId", categoriaId);
        return "home";
    }
}
