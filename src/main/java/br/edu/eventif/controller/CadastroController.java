package br.edu.eventif.controller;

import br.edu.eventif.dto.CadastroForm;
import br.edu.eventif.exception.EmailJaCadastradoException;
import br.edu.eventif.service.CadastroService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CadastroController {

    private final CadastroService cadastro;

    public CadastroController(CadastroService cadastro) {
        this.cadastro = cadastro;
    }

    @GetMapping("/cadastro")
    public String formulario(Model model) {
        model.addAttribute("cadastroForm", new CadastroForm());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("cadastroForm") CadastroForm form, BindingResult erros,
            HttpServletResponse response, RedirectAttributes redirect) {
        if (!erros.hasErrors()) {
            try {
                cadastro.cadastrar(form);
                redirect.addFlashAttribute("mensagemSucesso", "Conta criada com sucesso.");
                return "redirect:/login";
            } catch (EmailJaCadastradoException exception) {
                erros.rejectValue("email", "email.duplicado", exception.getMessage());
            }
        }

        form.setSenha(null);
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        return "cadastro";
    }
}
