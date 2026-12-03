package br.edu.eventif.controller;

import java.time.LocalDateTime;

import br.edu.eventif.entity.Categoria;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.CategoriaRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-admin-categoria;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin-categoria@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminCategoriaMvcTest {

    private static final String CATEGORIAS = "/admin/categorias";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CategoriaRepository categorias;

    @Autowired
    private EventoRepository eventos;

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void protegeRotasDeCategoriaParaAdministradores() throws Exception {
        mvc.perform(get(CATEGORIAS)).andExpect(status().is3xxRedirection());
        mvc.perform(get(CATEGORIAS).with(user("participante").roles("PARTICIPANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cadastraEditaEListaCategoriaComMensagensFlash() throws Exception {
        mvc.perform(get(CATEGORIAS + "/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/categoria-form"))
                .andExpect(content().string(containsString("name=\"nome\"")));

        mvc.perform(post(CATEGORIAS).with(csrf()).param("nome", "Ciência"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(CATEGORIAS))
                .andExpect(flash().attribute("mensagemSucesso", "Categoria criada com sucesso."));

        Categoria categoria = categorias.findAll().stream()
                .filter(item -> "Ciência".equals(item.getNome())).findFirst().orElseThrow();
        mvc.perform(get(CATEGORIAS + "/{id}/editar", categoria.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/categoria-form"))
                .andExpect(content().string(containsString("value=\"Ci&ecirc;ncia\"")));

        mvc.perform(post(CATEGORIAS + "/{id}", categoria.getId()).with(csrf()).param("nome", "Ciências"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("mensagemSucesso", "Categoria atualizada com sucesso."));

        mvc.perform(get(CATEGORIAS).flashAttr("mensagemSucesso", "Categoria atualizada com sucesso."))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/categorias"))
                .andExpect(content().string(containsString("Ciências")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        containsString("A lista de categorias será carregada aqui."))))
                .andExpect(content().string(containsString("data-bs-dismiss=\"alert\"")))
                .andExpect(content().string(containsString("aria-label=\"Fechar mensagem\"")))
                .andExpect(content().string(containsString("bootstrap.bundle.min.js")));

        assertThat(categorias.findById(categoria.getId()).orElseThrow().getNome()).isEqualTo("Ciências");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void excluirCategoriaPreservaEventoERemoveAssociacao() throws Exception {
        Categoria categoria = categorias.save(new Categoria("Temporária"));
        Usuario organizador = usuarios.findByEmail("admin-categoria@eventif.test").orElseThrow();
        LocalDateTime inicio = LocalDateTime.now().plusDays(2);
        Evento evento = eventos.save(new Evento("Evento preservado", "Descrição", "Auditório",
                inicio, inicio.plusHours(2), categoria, organizador));

        mvc.perform(post(CATEGORIAS + "/{id}/excluir", categoria.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(CATEGORIAS))
                .andExpect(flash().attribute("mensagemSucesso", "Categoria excluída com sucesso."));

        assertThat(categorias.findById(categoria.getId())).isEmpty();
        Evento preservado = eventos.findById(evento.getId()).orElseThrow();
        assertThat(preservado.getTitulo()).isEqualTo("Evento preservado");
        assertThat(preservado.getCategoria()).isNull();
    }
}
