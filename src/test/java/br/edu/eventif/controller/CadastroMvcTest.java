package br.edu.eventif.controller;

import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-cadastro;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CadastroMvcTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PasswordEncoder encoder;

    @Test
    void rendersPublicCadastroWithCsrf() throws Exception {
        mvc.perform(get("/cadastro"))
                .andExpect(status().isOk())
                .andExpect(view().name("cadastro"))
                .andExpect(unauthenticated())
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    void rendersPublicHome() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(containsString("Bem-vindo ao eventIF")));
    }

    @Test
    void rejectsPostWithoutCsrf() throws Exception {
        mvc.perform(post("/cadastro").param("nome", "Pessoa").param("email", "sem-token@eventif.test")
                        .param("senha", "senha-ficticia"))
                .andExpect(status().isForbidden());
        assertThat(usuarios.findByEmail("sem-token@eventif.test")).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(value = {
            "'', valido@eventif.test, senha-ficticia, nome, Informe o nome.",
            "Pessoa, '', senha-ficticia, email, Informe o e-mail.",
            "Pessoa, sem-arroba, senha-ficticia, email, Informe um e-mail válido.",
            "Pessoa, valido@eventif.test, '', senha, Informe a senha.",
            "Pessoa, valido@eventif.test, curta, senha, A senha deve ter pelo menos 8 caracteres."
    })
    void rendersFieldValidationErrors(String nome, String email, String senha, String campo, String mensagem)
            throws Exception {
        mvc.perform(post("/cadastro").with(csrf()).param("nome", nome).param("email", email).param("senha", senha))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("cadastro"))
                .andExpect(model().attributeHasFieldErrors("cadastroForm", campo))
                .andExpect(content().string(containsString(mensagem)))
                .andExpect(content().string(not(containsString("value=\"senha-ficticia\""))));
        assertThat(usuarios.findByEmail("valido@eventif.test")).isEmpty();
    }

    @Test
    void reportsNormalizedDuplicateAndKeepsNameAndEmailWithoutPassword() throws Exception {
        mvc.perform(post("/cadastro").with(csrf()).param("nome", "Pessoa de teste")
                        .param("email", "  ADMIN@EventIF.Test  ").param("senha", "senha-sem-reexibir"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("cadastro"))
                .andExpect(model().attributeHasFieldErrors("cadastroForm", "email"))
                .andExpect(content().string(containsString("E-mail já cadastrado")))
                .andExpect(content().string(containsString("value=\"Pessoa de teste\"")))
                .andExpect(content().string(containsString("value=\"admin@eventif.test\"")))
                .andExpect(content().string(not(containsString("senha-sem-reexibir"))));
        assertThat(usuarios.findByEmail("admin@eventif.test").orElseThrow().getNome())
                .isEqualTo("Administrador de teste");
    }

    @Test
    void registersAndAuthenticatesOnlyAsParticipantDespiteSubmittedRoles() throws Exception {
        var cadastro = mvc.perform(post("/cadastro").with(csrf()).param("nome", "Nova Pessoa")
                        .param("email", "  NOVA@EventIF.Test  ").param("senha", "senha-cadastro-ficticia")
                        .param("role", Perfil.ADMIN).param("perfil", Perfil.ADMIN)
                        .param("perfis[0].nome", Perfil.ADMIN).param("ativo", "false"))
                .andExpect(redirectedUrl("/login"))
                .andExpect(unauthenticated())
                .andExpect(flash().attribute("mensagemSucesso", "Conta criada com sucesso."))
                .andReturn();

        Usuario usuario = usuarios.findByEmail("nova@eventif.test").orElseThrow();
        assertThat(usuario.isAtivo()).isTrue();
        assertThat(usuario.getSenha()).isNotEqualTo("senha-cadastro-ficticia").startsWith("$2");
        assertThat(encoder.matches("senha-cadastro-ficticia", usuario.getSenha())).isTrue();

        mvc.perform(get("/login").flashAttrs(cadastro.getFlashMap()))
                .andExpect(content().string(containsString("Conta criada com sucesso.")));

        mvc.perform(post("/login").with(csrf()).param("email", "NOVA@eventif.test")
                        .param("password", "senha-cadastro-ficticia"))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withRoles("PARTICIPANTE"));
    }
}
