package br.edu.eventif.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import br.edu.eventif.dto.AtividadeForm;
import br.edu.eventif.dto.AtividadeOrganizadorView;
import br.edu.eventif.dto.CategoriaAdminView;
import br.edu.eventif.dto.EventoForm;
import br.edu.eventif.dto.EventoOrganizadorView;
import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Categoria;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.AcaoEvento;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.exception.AtividadeNaoEncontradaException;
import br.edu.eventif.exception.EventoNaoEncontradoException;
import br.edu.eventif.exception.RegraEventoException;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.CategoriaRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.InscricaoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import br.edu.eventif.enums.StatusInscricao;
import br.edu.eventif.util.EmailNormalizer;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventoOrganizadorService {

    private static final DateTimeFormatter DATA_FORMATADA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final Sort ORDENACAO_EVENTOS = Sort.by(Sort.Direction.ASC, "dataInicio");
    private static final Sort ORDENACAO_ATIVIDADES = Sort.by(Sort.Direction.ASC, "inicio");

    private final EventoRepository eventos;
    private final AtividadeRepository atividades;
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;
    private final InscricaoRepository inscricoes;

    public EventoOrganizadorService(EventoRepository eventos, AtividadeRepository atividades,
            CategoriaRepository categorias, UsuarioRepository usuarios, InscricaoRepository inscricoes) {
        this.eventos = eventos;
        this.atividades = atividades;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.inscricoes = inscricoes;
    }

    @Transactional(readOnly = true)
    public List<EventoOrganizadorView> listarEventos(String emailOrganizador) {
        Usuario organizador = buscarOrganizador(emailOrganizador);
        return eventos.findByOrganizadorId(organizador.getId(), ORDENACAO_EVENTOS)
                .stream().map(this::visualizarEvento).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaAdminView> listarCategorias() {
        return categorias.findAll(Sort.by(Sort.Direction.ASC, "nome")).stream()
                .map(categoria -> new CategoriaAdminView(categoria.getId(), categoria.getNome())).toList();
    }

    @Transactional
    public void criarEvento(String emailOrganizador, EventoForm formulario) {
        validarDatasEvento(formulario);
        Usuario organizador = buscarOrganizador(emailOrganizador);
        Categoria categoria = buscarCategoriaOpcional(formulario.getCategoriaId());
        Evento evento = new Evento(formulario.getTitulo(), formulario.getDescricao(), formulario.getLocal(),
                formulario.getDataInicio(), formulario.getDataFim(), categoria, organizador);
        evento.setStatus(StatusEvento.RASCUNHO);
        eventos.save(evento);
    }

    @Transactional(readOnly = true)
    public EventoForm buscarEventoParaEdicao(Long eventoId, String emailOrganizador) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);
        EventoForm formulario = new EventoForm();
        formulario.setTitulo(evento.getTitulo());
        formulario.setDescricao(evento.getDescricao());
        formulario.setLocal(evento.getLocal());
        formulario.setDataInicio(evento.getDataInicio());
        formulario.setDataFim(evento.getDataFim());
        formulario.setCategoriaId(evento.getCategoria() == null ? null : evento.getCategoria().getId());
        return formulario;
    }

    @Transactional
    public void atualizarEvento(Long eventoId, String emailOrganizador, EventoForm formulario) {
        validarDatasEvento(formulario);
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);
        validarPeriodoContraAtividades(eventoId, formulario);
        evento.setTitulo(formulario.getTitulo());
        evento.setDescricao(formulario.getDescricao());
        evento.setLocal(formulario.getLocal());
        evento.setDataInicio(formulario.getDataInicio());
        evento.setDataFim(formulario.getDataFim());
        evento.associarCategoria(buscarCategoriaOpcional(formulario.getCategoriaId()));
    }

    @Transactional
    public void excluirEvento(Long eventoId, String emailOrganizador) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);
        List<Atividade> associadas = atividades.findByEventoId(eventoId).stream()
                .sorted(java.util.Comparator.comparing(Atividade::getId))
                .map(atividade -> atividades.buscarPorIdParaAlteracao(atividade.getId())
                        .orElseThrow(() -> new AtividadeNaoEncontradaException(atividade.getId())))
                .toList();
        if (!associadas.isEmpty()) {
            inscricoes.excluirPorAtividadeIds(associadas.stream().map(Atividade::getId).toList());
            atividades.deleteAll(associadas);
        }
        eventos.delete(evento);
    }

    @Transactional
    public void executarAcao(Long eventoId, String emailOrganizador, AcaoEvento acao) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);
        StatusEvento atual = evento.getStatus();
        StatusEvento proximo = switch (acao) {
            case PUBLICAR -> transicionarSe(atual, StatusEvento.RASCUNHO, StatusEvento.PUBLICADO,
                    "Somente eventos em rascunho podem ser publicados.");
            case INICIAR -> transicionarSe(atual, StatusEvento.PUBLICADO, StatusEvento.EVENTO_INICIADO,
                    "Somente eventos publicados podem ser iniciados.");
            case ENCERRAR -> transicionarSe(atual, StatusEvento.EVENTO_INICIADO, StatusEvento.EVENTO_ENCERRADO,
                    "Somente eventos iniciados podem ser encerrados.");
            case DESPUBLICAR -> StatusEvento.RASCUNHO;
            case REABRIR -> transicionarSe(atual, StatusEvento.EVENTO_ENCERRADO, StatusEvento.PUBLICADO,
                    "Somente eventos encerrados podem ser reabertos.");
        };
        evento.setStatus(proximo);
    }

    @Transactional(readOnly = true)
    public List<AtividadeOrganizadorView> listarAtividades(Long eventoId, String emailOrganizador) {
        buscarEventoDoOrganizador(eventoId, emailOrganizador);
        return atividades.findByEventoId(eventoId, ORDENACAO_ATIVIDADES).stream()
                .map(this::visualizarAtividade).toList();
    }

    @Transactional(readOnly = true)
    public AtividadeForm buscarAtividadeParaEdicao(Long eventoId, Long atividadeId, String emailOrganizador) {
        Atividade atividade = buscarAtividadeDoEvento(eventoId, atividadeId, emailOrganizador);
        return formulario(atividade);
    }

    @Transactional
    public void criarAtividade(Long eventoId, String emailOrganizador, AtividadeForm formulario) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);
        validarDatasAtividade(evento, formulario);
        Atividade atividade = new Atividade(formulario.getTitulo(), formulario.getTipo(), formulario.getMinistrante(),
                formulario.getInicio(), formulario.getFim(), formulario.getCargaHoraria(), formulario.getVagas(),
                formulario.getInicioInscricao(), formulario.getFimInscricao(), evento);
        atividades.save(atividade);
    }

    @Transactional
    public void atualizarAtividade(Long eventoId, Long atividadeId, String emailOrganizador,
            AtividadeForm formulario) {
        Evento evento = buscarEventoDoOrganizador(eventoId, emailOrganizador);
        Atividade atividade = buscarAtividadeBloqueadaDoEvento(eventoId, atividadeId);
        validarDatasAtividade(evento, formulario);
        long inscricoesAtivas = inscricoes.countByAtividadeIdAndStatus(atividadeId, StatusInscricao.ATIVA);
        if (formulario.getVagas() != null && formulario.getVagas() < inscricoesAtivas) {
            throw new RegraEventoException("vagas",
                    "A quantidade de vagas não pode ser menor que o número de inscrições ativas ("
                            + inscricoesAtivas + ").");
        }
        atualizarCampos(atividade, formulario);
    }

    @Transactional
    public void excluirAtividade(Long eventoId, Long atividadeId, String emailOrganizador) {
        buscarEventoDoOrganizador(eventoId, emailOrganizador);
        Atividade atividade = buscarAtividadeBloqueadaDoEvento(eventoId, atividadeId);
        inscricoes.excluirPorAtividadeIds(List.of(atividadeId));
        atividades.delete(atividade);
    }

    private StatusEvento transicionarSe(StatusEvento atual, StatusEvento esperado, StatusEvento proximo,
            String mensagem) {
        if (atual != esperado) {
            throw new RegraEventoException(null, mensagem);
        }
        return proximo;
    }

    private void validarDatasEvento(EventoForm formulario) {
        if (formulario.getDataInicio() != null && formulario.getDataFim() != null
                && formulario.getDataFim().isBefore(formulario.getDataInicio())) {
            throw new RegraEventoException("dataFim", "O encerramento deve ser igual ou posterior ao início.");
        }
    }

    private void validarDatasAtividade(Evento evento, AtividadeForm formulario) {
        LocalDateTime inicio = formulario.getInicio();
        LocalDateTime fim = formulario.getFim();
        if (inicio != null && fim != null && !fim.isAfter(inicio)) {
            throw new RegraEventoException("fim", "O fim da atividade deve ser posterior ao início.");
        }
        if (inicio != null && evento.getDataInicio() != null && inicio.isBefore(evento.getDataInicio())) {
            throw new RegraEventoException("inicio", "A atividade deve começar dentro do período do evento.");
        }
        if (fim != null && evento.getDataFim() != null && fim.isAfter(evento.getDataFim())) {
            throw new RegraEventoException("fim", "A atividade deve terminar dentro do período do evento.");
        }
    }

    private void validarPeriodoContraAtividades(Long eventoId, EventoForm formulario) {
        for (Atividade atividade : atividades.findByEventoId(eventoId)) {
            if (formulario.getDataInicio() != null && atividade.getInicio().isBefore(formulario.getDataInicio())) {
                throw new RegraEventoException("dataInicio",
                        "O início do evento não pode ser posterior ao início de uma atividade existente.");
            }
            if (formulario.getDataFim() != null && atividade.getFim().isAfter(formulario.getDataFim())) {
                throw new RegraEventoException("dataFim",
                        "O encerramento do evento não pode ser anterior ao fim de uma atividade existente.");
            }
        }
    }

    private void atualizarCampos(Atividade atividade, AtividadeForm formulario) {
        atividade.setTitulo(formulario.getTitulo());
        atividade.setTipo(formulario.getTipo());
        atividade.setMinistrante(formulario.getMinistrante());
        atividade.setInicio(formulario.getInicio());
        atividade.setFim(formulario.getFim());
        atividade.setCargaHoraria(formulario.getCargaHoraria());
        atividade.setVagas(formulario.getVagas());
        atividade.setInicioInscricao(formulario.getInicioInscricao());
        atividade.setFimInscricao(formulario.getFimInscricao());
    }

    private AtividadeForm formulario(Atividade atividade) {
        AtividadeForm formulario = new AtividadeForm();
        formulario.setTitulo(atividade.getTitulo());
        formulario.setTipo(atividade.getTipo());
        formulario.setMinistrante(atividade.getMinistrante());
        formulario.setInicio(atividade.getInicio());
        formulario.setFim(atividade.getFim());
        formulario.setCargaHoraria(atividade.getCargaHoraria());
        formulario.setVagas(atividade.getVagas());
        formulario.setInicioInscricao(atividade.getInicioInscricao());
        formulario.setFimInscricao(atividade.getFimInscricao());
        return formulario;
    }

    private Categoria buscarCategoriaOpcional(Long categoriaId) {
        if (categoriaId == null) {
            return null;
        }
        return categorias.findById(categoriaId)
                .orElseThrow(() -> new RegraEventoException("categoriaId", "Selecione uma categoria existente."));
    }

    private Usuario buscarOrganizador(String email) {
        return usuarios.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new IllegalStateException("Organizador autenticado não encontrado."));
    }

    private Evento buscarEventoDoOrganizador(Long eventoId, String emailOrganizador) {
        Long organizadorId = buscarOrganizador(emailOrganizador).getId();
        return eventos.findByIdAndOrganizadorId(eventoId, organizadorId)
                .orElseThrow(() -> new EventoNaoEncontradoException(eventoId));
    }

    private Atividade buscarAtividadeDoEvento(Long eventoId, Long atividadeId, String emailOrganizador) {
        buscarEventoDoOrganizador(eventoId, emailOrganizador);
        return atividades.findById(atividadeId)
                .filter(atividade -> atividade.getEvento().getId().equals(eventoId))
                .orElseThrow(() -> new AtividadeNaoEncontradaException(atividadeId));
    }

    private Atividade buscarAtividadeBloqueadaDoEvento(Long eventoId, Long atividadeId) {
        return atividades.buscarPorIdParaAlteracao(atividadeId)
                .filter(atividade -> atividade.getEvento().getId().equals(eventoId))
                .orElseThrow(() -> new AtividadeNaoEncontradaException(atividadeId));
    }

    private EventoOrganizadorView visualizarEvento(Evento evento) {
        return new EventoOrganizadorView(evento.getId(), evento.getTitulo(), evento.getLocal(),
                DATA_FORMATADA.format(evento.getDataInicio()), DATA_FORMATADA.format(evento.getDataFim()),
                evento.getStatus(), evento.getAtividades().size());
    }

    private AtividadeOrganizadorView visualizarAtividade(Atividade atividade) {
        return new AtividadeOrganizadorView(atividade.getId(), atividade.getTitulo(), atividade.getTipo(),
                atividade.getMinistrante(), DATA_FORMATADA.format(atividade.getInicio()),
                DATA_FORMATADA.format(atividade.getFim()), atividade.getCargaHoraria(), atividade.getVagas(),
                DATA_FORMATADA.format(atividade.getInicioInscricao()),
                DATA_FORMATADA.format(atividade.getFimInscricao()));
    }
}
