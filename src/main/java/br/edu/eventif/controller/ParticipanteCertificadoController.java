package br.edu.eventif.controller;

import java.security.Principal;

import br.edu.eventif.exception.EventoNaoEncontradoException;
import br.edu.eventif.service.CertificadoService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/participante")
public class ParticipanteCertificadoController {

    private final CertificadoService certificados;

    public ParticipanteCertificadoController(CertificadoService certificados) {
        this.certificados = certificados;
    }

    @GetMapping("/eventos/{eventoId}/certificado")
    public String consultar(@PathVariable Long eventoId, Principal principal, Model model) {
        try {
            model.addAttribute("certificado", certificados.consultar(eventoId, principal));
        } catch (EventoNaoEncontradoException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "participante/certificado";
    }
}
