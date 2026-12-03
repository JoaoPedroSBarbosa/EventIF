package br.edu.eventif.service;

import java.util.List;

import br.edu.eventif.dto.AdminUsuarioResumo;
import br.edu.eventif.entity.Perfil;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.AcaoPerfilOrganizador;
import br.edu.eventif.exception.UsuarioNaoEncontradoException;
import br.edu.eventif.repository.PerfilRepository;
import br.edu.eventif.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUsuarioService {

    private static final int TAMANHO_PADRAO = 20;
    private static final Sort ORDENACAO = Sort.by("nome", "id");

    private final UsuarioRepository usuarios;
    private final PerfilRepository perfis;

    public AdminUsuarioService(UsuarioRepository usuarios, PerfilRepository perfis) {
        this.usuarios = usuarios;
        this.perfis = perfis;
    }

    @Transactional
    public void alterarPerfilOrganizador(Long id, AcaoPerfilOrganizador acao) {
        Usuario usuario = usuarios.buscarPorIdParaAlterarPerfis(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));
        Perfil organizador = perfis.findByNome(Perfil.ORGANIZADOR)
                .orElseThrow(() -> new IllegalStateException("O perfil ROLE_ORGANIZADOR não foi inicializado."));

        switch (acao) {
            case CONCEDER -> {
                if (!usuario.getPerfis().contains(organizador)) {
                    usuario.adicionarPerfil(organizador);
                }
            }
            case RETIRAR -> usuario.removerPerfil(organizador);
        }
    }

    @Transactional(readOnly = true)
    public Page<AdminUsuarioResumo> listar(Pageable pageable) {
        Pageable paginacao = pageable.isPaged()
                ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), ORDENACAO)
                : PageRequest.of(0, TAMANHO_PADRAO, ORDENACAO);

        Page<Usuario> pagina = usuarios.findAll(paginacao);
        if (pagina.hasContent()) {
            List<Long> ids = pagina.getContent().stream().map(Usuario::getId).toList();
            // A consulta inicializa os perfis das mesmas entidades gerenciadas na página.
            usuarios.buscarComPerfisPorIds(ids);
        }

        return pagina.map(usuario -> new AdminUsuarioResumo(
                usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPerfis().stream().map(Perfil::getNome).sorted().toList(),
                usuario.isAtivo()));
    }
}
