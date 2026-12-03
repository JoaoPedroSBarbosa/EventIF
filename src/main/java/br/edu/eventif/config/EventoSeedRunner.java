package br.edu.eventif.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.edu.eventif.entity.Atividade;
import br.edu.eventif.entity.Categoria;
import br.edu.eventif.entity.Evento;
import br.edu.eventif.entity.Usuario;
import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.repository.AtividadeRepository;
import br.edu.eventif.repository.CategoriaRepository;
import br.edu.eventif.repository.EventoRepository;
import br.edu.eventif.repository.UsuarioRepository;
import br.edu.eventif.util.EmailNormalizer;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@Order(2)
public class EventoSeedRunner implements ApplicationRunner {

    private static final String CATEGORIA_TECNOLOGIA = "Tecnologia";
    private static final String CATEGORIA_EDUCACAO = "Educação";

    private final CategoriaRepository categorias;
    private final EventoRepository eventos;
    private final AtividadeRepository atividades;
    private final UsuarioRepository usuarios;
    private final Environment environment;

    public EventoSeedRunner(CategoriaRepository categorias, EventoRepository eventos,
            AtividadeRepository atividades, UsuarioRepository usuarios, Environment environment) {
        this.categorias = categorias;
        this.eventos = eventos;
        this.atividades = atividades;
        this.usuarios = usuarios;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String organizerEmail = EmailNormalizer.normalize(
                environment.getProperty("DEMO_ORGANIZADOR_EMAIL", "organizador@eventif.local"));
        Usuario organizador = usuarios.findByEmail(organizerEmail)
                .orElseThrow(() -> new IllegalStateException(
                        "O usuário de demonstração do organizador deve ser criado antes do seed de eventos."));

        Categoria tecnologia = ensureCategoria(CATEGORIA_TECNOLOGIA);
        Categoria educacao = ensureCategoria(CATEGORIA_EDUCACAO);

        seedEvento(organizador, tecnologia,
                "Jornada de Tecnologia Aplicada",
                "Encontro de demonstração sobre soluções e práticas de tecnologia.",
                "Auditório Central", 30,
                new String[][] {
                        {"Desenvolvimento de aplicações", "PALESTRA", "Equipe de Tecnologia", "2.00", "60"},
                        {"Introdução à automação", "OFICINA", "Equipe de Tecnologia", "1.50", "35"}
                });

        seedEvento(organizador, educacao,
                "Encontro de Educação e Inovação",
                "Encontro de demonstração sobre práticas e ferramentas educacionais.",
                "Sala Multiuso", 45,
                new String[][] {
                        {"Metodologias ativas", "PALESTRA", "Equipe de Educação", "2.00", "50"},
                        {"Recursos digitais em sala", "OFICINA", "Equipe de Educação", "1.50", "30"}
                });
    }

    private Categoria ensureCategoria(String nome) {
        return categorias.findFirstByNomeOrderByIdAsc(nome)
                .orElseGet(() -> categorias.save(new Categoria(nome)));
    }

    private void seedEvento(Usuario organizador, Categoria categoria, String titulo,
            String descricao, String local, int diasAteInicio, String[][] atividadesSeed) {
        if (eventos.findFirstByTituloAndOrganizadorIdOrderByIdAsc(titulo, organizador.getId()).isPresent()) {
            return;
        }

        LocalDateTime agora = LocalDateTime.now().withNano(0);
        LocalDateTime inicio = agora.plusDays(diasAteInicio).withHour(9).withMinute(0).withSecond(0);
        LocalDateTime fim = inicio.plusDays(1).withHour(17);
        LocalDateTime fimInscricao = inicio.minusDays(1);

        Evento evento = new Evento(titulo, descricao, local, inicio, fim, categoria, organizador);
        evento.setStatus(StatusEvento.PUBLICADO);
        evento = eventos.save(evento);

        for (int indice = 0; indice < atividadesSeed.length; indice++) {
            String[] dados = atividadesSeed[indice];
            LocalDateTime inicioAtividade = inicio.plusHours(1L + indice * 3L);
            LocalDateTime fimAtividade = inicioAtividade.plusHours(indice == 0 ? 2 : 1);
            Atividade atividade = new Atividade(
                    dados[0], br.edu.eventif.enums.TipoAtividade.valueOf(dados[1]), dados[2], inicioAtividade, fimAtividade,
                    new BigDecimal(dados[3]), Integer.valueOf(dados[4]), agora, fimInscricao, evento);
            atividades.save(atividade);
        }
    }
}
