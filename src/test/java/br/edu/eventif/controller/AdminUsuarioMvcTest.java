package br.edu.eventif.controller;

import java.nio.charset.StandardCharsets;

import br.edu.eventif.dto.AdminUsuarioResumo;
import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import br.edu.eventif.service.AdminUsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:eventif-admin-mvc;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "ADMIN_EMAIL=admin@eventif.test",
        "ADMIN_NAME=Administrador de teste",
        "ADMIN_PASSWORD=senha-admin-ficticia"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminUsuarioMvcTest {

    private static final String LISTA = "/admin/usuarios";
    private static final String ORGANIZADOR = LISTA + "/{id}/organizador";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PerfilRepository perfis;

    @Autowired
    private TransactionTemplate transacoes;

    @MockitoSpyBean
    private AdminUsuarioService service;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listsUsersWithDefaultPagination() throws Exception {
        Page<?> pagina = listar();
        assertThat(pagina.getSize()).isEqualTo(20);
        assertThat(pagina.getNumber()).isZero();
        assertThat(pagina.getContent()).anySatisfy(item -> {
            assertThat(item).isInstanceOfSatisfying(AdminUsuarioResumo.class, admin -> {
                assertThat(admin.email()).isEqualTo("admin@eventif.test");
                assertThat(admin.perfis()).containsExactly(Perfil.ADMIN);
            });
        });
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void acceptsPaginationAndKeepsFixedSort() throws Exception {
        MvcResult resultado = mvc.perform(get(LISTA).param("page", "1").param("size", "2")
                        .param("sort", "email,desc"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/usuarios"))
                .andReturn();

        Page<?> pagina = paginaDoModel(resultado);
        assertThat(pagina.getNumber()).isEqualTo(1);
        assertThat(pagina.getSize()).isEqualTo(2);
        assertThat(pagina.getSort()).isEqualTo(Sort.by("nome", "id"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void capsPageSizeAt100() throws Exception {
        MvcResult resultado = mvc.perform(get(LISTA).param("size", "1000"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(paginaDoModel(resultado).getSize()).isEqualTo(100);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5"})
    @WithMockUser(roles = "ADMIN")
    void raisesNonPositivePageSizeToOne(String size) throws Exception {
        MvcResult resultado = mvc.perform(get(LISTA).param("size", size))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(paginaDoModel(resultado).getSize()).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2147483648", "-2147483649"})
    @WithMockUser(roles = "ADMIN")
    void rejectsSizeOutsideIntRangeBeforeCallingService(String size) throws Exception {
        mvc.perform(get(LISTA).param("size", size)).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rejectsOffsetAboveJpaLimitBeforeCallingService() throws Exception {
        mvc.perform(get(LISTA).param("page", "21474837").param("size", "100"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void acceptsPageJustBelowJpaOffsetLimitAfterCappingSize() throws Exception {
        MvcResult resultado = mvc.perform(get(LISTA).param("page", "21474836").param("size", "1000"))
                .andExpect(status().isOk())
                .andReturn();

        Page<?> pagina = paginaDoModel(resultado);
        assertThat(pagina.getNumber()).isEqualTo(21474836);
        assertThat(pagina.getSize()).isEqualTo(100);
        assertThat(pagina.getPageable().getOffset()).isEqualTo(2147483600L);
    }

    @Test
    void redirectsAnonymousVisitorToLogin() throws Exception {
        mvc.perform(get(LISTA)).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(post(ORGANIZADOR, 1L).with(csrf()).param("acao", "CONCEDER"))
                .andExpect(redirectedUrlPattern("**/login"));
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PARTICIPANTE", "ORGANIZADOR"})
    void deniesListAndUpdatesToNonAdmins(String role) throws Exception {
        mvc.perform(get(LISTA).with(user("pessoa").roles(role))).andExpect(status().isForbidden());
        mvc.perform(post(ORGANIZADOR, 1L).with(user("pessoa").roles(role)).with(csrf())
                        .param("acao", "CONCEDER"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "ROLE_ADMIN", "conceder"})
    @WithMockUser(roles = "ADMIN")
    void rejectsMissingBlankOrInvalidActionBeforeCallingService(String acao) throws Exception {
        var requisicao = post(ORGANIZADOR, 1L).with(csrf());
        if (acao != null) {
            requisicao.param("acao", acao);
        }

        mvc.perform(requisicao).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void returns404ForUnknownUser() throws Exception {
        mvc.perform(post(ORGANIZADOR, Long.MAX_VALUE).with(csrf()).param("acao", "RETIRAR"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rejectsPostWithoutCsrf() throws Exception {
        mvc.perform(post(ORGANIZADOR, 1L).param("acao", "CONCEDER"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void grantsAndRevokesOnlyOrganizerDespiteExtraProfileParameters() throws Exception {
        Long id = transacoes.execute(status -> {
            Usuario participante = new Usuario("Participante", "participante-mvc@eventif.test", "hash-ficticio", true);
            participante.adicionarPerfil(perfis.findByNome(Perfil.PARTICIPANTE).orElseThrow());
            return usuarios.save(participante).getId();
        });

        mvc.perform(post(ORGANIZADOR, id).with(csrf()).param("acao", "CONCEDER")
                        .param("perfil", Perfil.ADMIN).param("role", Perfil.ADMIN))
                .andExpect(redirectedUrl(LISTA))
                .andExpect(flash().attribute("mensagemSucesso", "Perfil de organizador concedido com sucesso."));
        assertPerfis(id, Perfil.PARTICIPANTE, Perfil.ORGANIZADOR);

        mvc.perform(post(ORGANIZADOR, id).with(csrf()).param("acao", "RETIRAR")
                        .param("perfil", Perfil.PARTICIPANTE))
                .andExpect(redirectedUrl(LISTA))
                .andExpect(flash().attribute("mensagemSucesso", "Perfil de organizador retirado com sucesso."));
        assertPerfis(id, Perfil.PARTICIPANTE);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rendersUserTableProfilesAccountStatesAndProtectedActions() throws Exception {
        Long inativo = criarUsuarioDaTela("Conta inativa", "inativo-tela", false, Perfil.PARTICIPANTE);
        Long organizador = criarUsuarioDaTela("Conta organizadora", "organizador-tela", true,
                Perfil.PARTICIPANTE, Perfil.ORGANIZADOR);

        String html = mvc.perform(get(LISTA)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(html).contains("<table", "Nome", "E-mail", "Perfis", "Estado da conta", "Ações", Perfil.ADMIN)
                .doesNotContain("hash-teste-da-tela");
        assertThat(linhaDoUsuario(html, inativo))
                .contains("Conta inativa", "inativo-tela@eventif.test", Perfil.PARTICIPANTE, "Inativo")
                .doesNotContain(Perfil.ORGANIZADOR);
        assertThat(linhaDoUsuario(html, organizador))
                .contains("Conta organizadora", Perfil.PARTICIPANTE, Perfil.ORGANIZADOR, "Ativo");
        assertThat(formularioDoUsuario(html, inativo))
                .contains("method=\"post\"", "name=\"acao\" value=\"CONCEDER\"", "Conceder organizador",
                        "name=\"_csrf\"")
                .doesNotContain("RETIRAR", Perfil.ADMIN);
        assertThat(formularioDoUsuario(html, organizador))
                .contains("method=\"post\"", "name=\"acao\" value=\"RETIRAR\"", "Retirar organizador",
                        "name=\"_csrf\"")
                .doesNotContain("CONCEDER", Perfil.ADMIN);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rendersPaginationWithCurrentPageAndKeepsSizeInLinks() throws Exception {
        criarUsuarioDaTela("Página A", "pagina-a", true);
        criarUsuarioDaTela("Página B", "pagina-b", true);
        criarUsuarioDaTela("Página C", "pagina-c", true);

        MvcResult primeira = mvc.perform(get(LISTA).param("page", "0").param("size", "2"))
                .andExpect(status().isOk()).andReturn();
        int total = paginaDoModel(primeira).getTotalPages();
        assertThat(total).isGreaterThan(1);
        assertThat(primeira.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("aria-current=\"page\">Página 1 de " + total, "page=1&amp;size=2", ">Próxima</a>")
                .doesNotContain(">Anterior</a>");

        String ultima = mvc.perform(get(LISTA).param("page", Integer.toString(total - 1)).param("size", "2"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(ultima).contains("aria-current=\"page\">Página " + total + " de " + total,
                        "page=" + (total - 2) + "&amp;size=2", ">Anterior</a>")
                .doesNotContain(">Próxima</a>");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void hidesNextLinkForLargestAcceptedPageIndex() throws Exception {
        String html = mvc.perform(get(LISTA).param("page", Integer.toString(Integer.MAX_VALUE)).param("size", "1"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(html).contains("Nenhum usuário nesta página.", "Página 2147483648 de ")
                .doesNotContain(">Próxima</a>");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rendersSuccessAndErrorFlashMessagesWithSharedFragment() throws Exception {
        mvc.perform(get(LISTA).flashAttr("mensagemSucesso", "Perfil concedido.")
                        .flashAttr("mensagemErro", "Não foi possível alterar o perfil."))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Perfil concedido.")))
                .andExpect(content().string(containsString("Não foi possível alterar o perfil.")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rendersEmptyListWithoutTableOrPagination() throws Exception {
        doReturn(Page.empty(PageRequest.of(0, 20))).when(service).listar(PageRequest.of(0, 20));

        String html = mvc.perform(get(LISTA)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(html).contains("Nenhum usuário cadastrado.")
                .doesNotContain("<table", "aria-label=\"Paginação de usuários\"");
    }

    private Long criarUsuarioDaTela(String nome, String identificador, boolean ativo, String... nomesPerfis) {
        return transacoes.execute(status -> {
            Usuario usuario = new Usuario(nome, identificador + "@eventif.test", "hash-teste-da-tela", ativo);
            for (String perfil : nomesPerfis) {
                usuario.adicionarPerfil(perfis.findByNome(perfil).orElseThrow());
            }
            return usuarios.save(usuario).getId();
        });
    }

    private String linhaDoUsuario(String html, Long id) {
        String action = "action=\"" + LISTA + "/" + id + "/organizador\"";
        int inicioAcao = html.indexOf(action);
        assertThat(inicioAcao).isGreaterThanOrEqualTo(0);
        return html.substring(html.lastIndexOf("<tr", inicioAcao), html.indexOf("</tr>", inicioAcao));
    }

    private String formularioDoUsuario(String html, Long id) {
        String linha = linhaDoUsuario(html, id);
        return linha.substring(linha.indexOf("<form"), linha.indexOf("</form>"));
    }

    private Page<?> listar() throws Exception {
        return paginaDoModel(mvc.perform(get(LISTA))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/usuarios"))
                .andReturn());
    }

    private Page<?> paginaDoModel(MvcResult resultado) {
        return (Page<?>) resultado.getModelAndView().getModel().get("usuarios");
    }

    private void assertPerfis(Long id, String... esperados) {
        transacoes.executeWithoutResult(status -> assertThat(usuarios.findById(id).orElseThrow().getPerfis())
                .extracting(Perfil::getNome).containsExactlyInAnyOrder(esperados));
    }
}
