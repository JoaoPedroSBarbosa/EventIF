package br.edu.eventif.security;

import java.util.Arrays;

import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-pr3;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin@eventif.test",
        "ADMIN_NAME=Administrador de Teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(AuthenticationSecurityMvcTest.TestRoutes.class)
class AuthenticationSecurityMvcTest {

    private static final String PASSWORD = "senha-usuario-ficticia";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PerfilRepository perfis;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void prepareAccounts() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            ensureUser("participante", true, Perfil.PARTICIPANTE);
            ensureUser("organizador", true, Perfil.ORGANIZADOR);
            ensureUser("inativo", false, Perfil.PARTICIPANTE);
            ensureUser("multiperfil", true, Perfil.ADMIN, Perfil.ORGANIZADOR, Perfil.PARTICIPANTE);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/eventos/exemplo", "/cadastro"})
    void exposesPublicRoutes(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isOk());
    }

    @Test
    void rendersLoginFormWithCsrf() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"email\"")))
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(matchesPattern(
                        "(?s).*<form\\b(?=[^>]*\\baction=\"/login\")(?=[^>]*\\bmethod=\"post\")[^>]*>"
                                + "(?:(?!</form>).)*<input\\b(?=[^>]*\\bname=\"_csrf\")"
                                + "(?=[^>]*\\btype=\"hidden\")(?=[^>]*\\bvalue=\"[^\"]+\")[^>]*>.*")));
    }

    @Test
    void authenticatesActiveUserAndKeepsSession() throws Exception {
        MockHttpSession session = login("  PARTICIPANTE@EventIF.Test  ", PASSWORD, Perfil.PARTICIPANTE);
        mvc.perform(get("/area-autenticada").session(session)).andExpect(status().isOk());
        mvc.perform(get("/login").session(session)).andExpect(redirectedUrl("/"));
    }

    @ParameterizedTest
    @CsvSource({
            "inativo@eventif.test, senha-usuario-ficticia",
            "participante@eventif.test, senha-incorreta",
            "desconhecido@eventif.test, senha-usuario-ficticia"
    })
    void presentsSameFailureWithoutAuthenticating(String email, String password) throws Exception {
        mvc.perform(post("/login").with(csrf()).param("email", email).param("password", password))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());

        mvc.perform(get("/login").param("error", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Credenciais inválidas")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/area-autenticada", "/admin/exemplo", "/organizador/exemplo"})
    void redirectsVisitorsToLogin(String path) throws Exception {
        mvc.perform(get(path)).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void participantCannotAccessAdminOrOrganizerRoutes() throws Exception {
        MockHttpSession session = login("participante@eventif.test", PASSWORD, Perfil.PARTICIPANTE);
        mvc.perform(get("/admin/exemplo").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/organizador/exemplo").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void organizerCannotAccessAdminRoutes() throws Exception {
        MockHttpSession session = login("organizador@eventif.test", PASSWORD, Perfil.ORGANIZADOR);
        mvc.perform(get("/organizador/exemplo").session(session)).andExpect(status().isOk());
        mvc.perform(get("/admin/exemplo").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void adminHasOnlyAdminAuthority() throws Exception {
        MockHttpSession session = login("admin@eventif.test", "senha-admin-ficticia", Perfil.ADMIN);
        mvc.perform(get("/admin/exemplo").session(session)).andExpect(status().isOk());
        mvc.perform(get("/organizador/exemplo").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void combinesAuthoritiesFromAllAssignedRoles() throws Exception {
        MockHttpSession session = login("multiperfil@eventif.test", PASSWORD,
                Perfil.ADMIN, Perfil.ORGANIZADOR, Perfil.PARTICIPANTE);
        mvc.perform(get("/admin/exemplo").session(session)).andExpect(status().isOk());
        mvc.perform(get("/organizador/exemplo").session(session)).andExpect(status().isOk());
    }

    @Test
    void rendersForbiddenErrorWithItsOriginalStatus() throws Exception {
        MockHttpSession session = login("participante@eventif.test", PASSWORD, Perfil.PARTICIPANTE);
        MvcResult denied = mvc.perform(get("/admin/exemplo").session(session))
                .andExpect(status().isForbidden())
                .andReturn();
        String csrfAttribute = CsrfToken.class.getName();

        // MockMvc não faz o despacho de erro do contêiner na mesma requisição.
        mvc.perform(get("/error").session(session).accept("text/html")
                        .requestAttr(csrfAttribute, denied.getRequest().getAttribute(csrfAttribute))
                        .with(request -> {
                            request.setDispatcherType(DispatcherType.ERROR);
                            return request;
                        })
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 403)
                        .requestAttr(RequestDispatcher.ERROR_REQUEST_URI, "/admin/exemplo"))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("Acesso negado")))
                .andExpect(content().string(matchesPattern(
                        "(?s).*<form\\b(?=[^>]*\\baction=\"/logout\")(?=[^>]*\\bmethod=\"post\")[^>]*>"
                                + "(?:(?!</form>).)*<input\\b(?=[^>]*\\bname=\"_csrf\")"
                                + "(?=[^>]*\\btype=\"hidden\")(?=[^>]*\\bvalue=\"[^\"]+\")[^>]*>.*")));
    }

    @Test
    void rejectsLoginWithoutCsrf() throws Exception {
        mvc.perform(post("/login").param("email", "participante@eventif.test").param("password", PASSWORD))
                .andExpect(status().isForbidden())
                .andExpect(unauthenticated());
    }

    @Test
    void onlyPostWithCsrfInvalidatesSession() throws Exception {
        MockHttpSession session = login("participante@eventif.test", PASSWORD, Perfil.PARTICIPANTE);

        mvc.perform(get("/logout").session(session)).andExpect(authenticated());
        mvc.perform(post("/logout").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/area-autenticada").session(session)).andExpect(status().isOk());

        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());
        assertThat(session.isInvalid()).isTrue();
        mvc.perform(get("/area-autenticada")).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/login").param("logout", ""))
                .andExpect(content().string(containsString("Sessão encerrada.")));
    }

    private MockHttpSession login(String email, String password, String... roles) throws Exception {
        MvcResult result = mvc.perform(post("/login").with(csrf()).param("email", email).param("password", password))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withAuthorities(Arrays.stream(roles).map(SimpleGrantedAuthority::new).toList()))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private void ensureUser(String name, boolean ativo, String... roles) {
        String email = name + "@eventif.test";
        if (usuarios.findByEmail(email).isEmpty()) {
            Usuario usuario = new Usuario(name, email, encoder.encode(PASSWORD), ativo);
            for (String role : roles) {
                usuario.adicionarPerfil(perfis.findByNome(role).orElseThrow());
            }
            usuarios.save(usuario);
        }
    }

    @RestController
    static class TestRoutes {

        @GetMapping({"/", "/eventos/exemplo", "/cadastro", "/area-autenticada", "/admin/exemplo", "/organizador/exemplo"})
        String respond() {
            return "Rota de teste";
        }
    }
}
