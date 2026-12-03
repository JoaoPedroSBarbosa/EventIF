package br.edu.eventif.service;

import java.util.List;

import br.edu.eventif.dto.CategoriaAdminView;
import br.edu.eventif.dto.CategoriaForm;
import br.edu.eventif.entity.Categoria;
import br.edu.eventif.exception.CategoriaNaoEncontradaException;
import br.edu.eventif.repository.CategoriaRepository;
import br.edu.eventif.repository.EventoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminCategoriaService {

    private final CategoriaRepository categorias;
    private final EventoRepository eventos;

    public AdminCategoriaService(CategoriaRepository categorias, EventoRepository eventos) {
        this.categorias = categorias;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<CategoriaAdminView> listar() {
        return categorias.findAll(Sort.by(Sort.Direction.ASC, "nome")).stream()
                .map(categoria -> new CategoriaAdminView(categoria.getId(), categoria.getNome()))
                .toList();
    }

    @Transactional
    public CategoriaAdminView criar(CategoriaForm formulario) {
        Categoria categoria = categorias.save(new Categoria(formulario.getNome()));
        return visualizar(categoria);
    }

    @Transactional(readOnly = true)
    public CategoriaForm buscarParaEdicao(Long id) {
        return new CategoriaForm(buscar(id).getNome());
    }

    @Transactional
    public void atualizar(Long id, CategoriaForm formulario) {
        Categoria categoria = buscar(id);
        categoria.setNome(formulario.getNome());
    }

    @Transactional
    public void excluir(Long id) {
        if (!categorias.existsById(id)) {
            throw new CategoriaNaoEncontradaException(id);
        }
        eventos.desassociarCategoria(id);
        categorias.deleteById(id);
    }

    private Categoria buscar(Long id) {
        return categorias.findById(id).orElseThrow(() -> new CategoriaNaoEncontradaException(id));
    }

    private CategoriaAdminView visualizar(Categoria categoria) {
        return new CategoriaAdminView(categoria.getId(), categoria.getNome());
    }
}
