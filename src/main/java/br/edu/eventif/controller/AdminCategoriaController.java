package br.edu.eventif.controller;

import br.edu.eventif.dto.CategoriaForm;
import br.edu.eventif.exception.CategoriaNaoEncontradaException;
import br.edu.eventif.service.AdminCategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categorias")
public class AdminCategoriaController {

    private final AdminCategoriaService categorias;

    public AdminCategoriaController(AdminCategoriaService categorias) {
        this.categorias = categorias;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categorias.listar());
        return "admin/categorias";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("categoriaForm", new CategoriaForm());
        model.addAttribute("categoriaId", null);
        return "admin/categoria-form";
    }

    @PostMapping
    public String criar(@ModelAttribute("categoriaForm") CategoriaForm formulario,
            RedirectAttributes redirect) {
        categorias.criar(formulario);
        redirect.addFlashAttribute("mensagemSucesso", "Categoria criada com sucesso.");
        return "redirect:/admin/categorias";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        try {
            model.addAttribute("categoriaForm", categorias.buscarParaEdicao(id));
        } catch (CategoriaNaoEncontradaException exception) {
            throw naoEncontrada(id, exception);
        }
        model.addAttribute("categoriaId", id);
        return "admin/categoria-form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id, @ModelAttribute("categoriaForm") CategoriaForm formulario,
            RedirectAttributes redirect) {
        try {
            categorias.atualizar(id, formulario);
        } catch (CategoriaNaoEncontradaException exception) {
            throw naoEncontrada(id, exception);
        }
        redirect.addFlashAttribute("mensagemSucesso", "Categoria atualizada com sucesso.");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            categorias.excluir(id);
        } catch (CategoriaNaoEncontradaException exception) {
            throw naoEncontrada(id, exception);
        }
        redirect.addFlashAttribute("mensagemSucesso", "Categoria excluída com sucesso.");
        return "redirect:/admin/categorias";
    }

    private ResponseStatusException naoEncontrada(Long id, CategoriaNaoEncontradaException cause) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada: " + id, cause);
    }
}
