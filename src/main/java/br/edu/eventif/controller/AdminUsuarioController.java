package br.edu.eventif.controller;

import br.edu.eventif.enums.AcaoPerfilOrganizador;
import br.edu.eventif.exception.UsuarioNaoEncontradoException;
import br.edu.eventif.service.AdminUsuarioService;
import org.springframework.data.domain.PageRequest;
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
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private static final int TAMANHO_MAXIMO = 100;

    private final AdminUsuarioService usuarios;

    public AdminUsuarioController(AdminUsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size, Model model) {
        int numero = Math.max(0, page);
        int tamanho = Math.clamp(size, 1, TAMANHO_MAXIMO);
        if ((long) numero * tamanho > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Página fora do intervalo permitido.");
        }

        PageRequest paginacao = PageRequest.of(numero, tamanho);
        model.addAttribute("usuarios", usuarios.listar(paginacao));
        return "admin/usuarios";
    }

    @PostMapping("/{id}/organizador")
    public String alterarPerfilOrganizador(@PathVariable Long id, @RequestParam AcaoPerfilOrganizador acao,
            RedirectAttributes redirect) {
        try {
            usuarios.alterarPerfilOrganizador(id, acao);
        } catch (UsuarioNaoEncontradoException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        }

        String mensagem = switch (acao) {
            case CONCEDER -> "Perfil de organizador concedido com sucesso.";
            case RETIRAR -> "Perfil de organizador retirado com sucesso.";
        };
        redirect.addFlashAttribute("mensagemSucesso", mensagem);
        return "redirect:/admin/usuarios";
    }
}
