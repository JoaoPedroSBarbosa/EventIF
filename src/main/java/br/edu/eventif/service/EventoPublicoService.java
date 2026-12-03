package br.edu.eventif.service;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import br.edu.eventif.dto.AtividadePublica;
import br.edu.eventif.dto.CategoriaFiltroView;
import br.edu.eventif.dto.EventoPublico;
import br.edu.eventif.dto.InscricoesAtivasPorAtividade;
import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Categoria;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.enums.StatusInscricao;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.CategoriaRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.InscricaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EventoPublicoService {

    private static final int TAMANHO_PAGINA = 9;
    private static final DateTimeFormatter DATA_FORMATADA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private final EventoRepository eventos;
    private final CategoriaRepository categorias;
    private final AtividadeRepository atividades;
    private final InscricaoRepository inscricoes;

    public EventoPublicoService(EventoRepository eventos, CategoriaRepository categorias,
            AtividadeRepository atividades, InscricaoRepository inscricoes) {
        this.eventos = eventos;
        this.categorias = categorias;
        this.atividades = atividades;
        this.inscricoes = inscricoes;
    }

    public List<CategoriaFiltroView> listarCategorias() {
        return categorias.findAll(Sort.by(Sort.Direction.ASC, "nome")).stream()
                .map(categoria -> new CategoriaFiltroView(categoria.getId(), categoria.getNome()))
                .toList();
    }

    public Page<EventoPublico> listarEventosPublicados(Integer pagina, Long categoriaId) {
        Pageable pageable = PageRequest.of(Math.max(0, pagina == null ? 0 : pagina), TAMANHO_PAGINA,
                Sort.by(Sort.Direction.ASC, "dataInicio"));
        Page<Evento> resultado = categoriaId == null
                ? eventos.findByStatus(StatusEvento.PUBLICADO, pageable)
                : eventos.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoriaId, pageable);
        return resultado.map(this::resumir);
    }

    public Optional<EventoPublico> buscarEventoPublicado(Long id) {
        return eventos.findById(id)
                .filter(evento -> evento.getStatus() == StatusEvento.PUBLICADO)
                .map(this::detalhar);
    }

    public Optional<EventoPublico> buscarDetalhes(Long id) {
        return eventos.findById(id).map(this::detalhar);
    }

    private EventoPublico resumir(Evento evento) {
        return criarDto(evento, List.of());
    }

    private EventoPublico detalhar(Evento evento) {
        List<Atividade> atividadesDoEvento = atividades.findByEventoId(evento.getId()).stream()
                .sorted(Comparator.comparing(Atividade::getInicio)).toList();
        Map<Long, Long> totais = atividadesDoEvento.isEmpty() ? Map.of()
                : inscricoes.contarAtivasPorAtividadeIds(
                        atividadesDoEvento.stream().map(Atividade::getId).toList(), StatusInscricao.ATIVA)
                        .stream().collect(Collectors.toMap(InscricoesAtivasPorAtividade::atividadeId,
                                InscricoesAtivasPorAtividade::total));
        List<AtividadePublica> atividadesPublicas = atividadesDoEvento.stream()
                .map(atividade -> mapearAtividade(atividade, totais.getOrDefault(atividade.getId(), 0L)))
                .toList();
        return criarDto(evento, atividadesPublicas);
    }

    private AtividadePublica mapearAtividade(Atividade atividade, long inscricoesAtivas) {
        return new AtividadePublica(atividade.getId(), atividade.getTitulo(), atividade.getTipo().name(), atividade.getMinistrante(),
                atividade.getInicio().toString(), DATA_FORMATADA.format(atividade.getInicio()),
                atividade.getFim().toString(), DATA_FORMATADA.format(atividade.getFim()),
                atividade.getCargaHoraria(), atividade.getVagas(),
                atividade.getVagas() - inscricoesAtivas);
    }

    private EventoPublico criarDto(Evento evento, List<AtividadePublica> atividades) {
        String categoria = evento.getCategoria() == null ? null : evento.getCategoria().getNome();
        return new EventoPublico(evento.getId(), evento.getTitulo(), evento.getDescricao(), evento.getLocal(),
                categoria, evento.getStatus(), evento.getDataInicio().toString(), DATA_FORMATADA.format(evento.getDataInicio()),
                evento.getDataFim().toString(), DATA_FORMATADA.format(evento.getDataFim()), atividades);
    }
}
