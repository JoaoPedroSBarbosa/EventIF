package br.edu.eventif.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import br.edu.eventif.enums.TipoAtividade;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "atividade")
public class Atividade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(32)")
    private TipoAtividade tipo;
    private String ministrante;
    @NotNull
    @Column(nullable = false)
    private LocalDateTime inicio;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime fim;

    @NotNull(message = "Informe a carga horária.")
    @Positive(message = "A carga horária deve ser positiva.")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal cargaHoraria;

    @NotNull(message = "Informe a quantidade de vagas.")
    @Positive(message = "A quantidade de vagas deve ser positiva.")
    @Column(nullable = false)
    private Integer vagas;

    @NotNull(message = "Informe o início do período de inscrição.")
    @Column(nullable = false)
    private LocalDateTime inicioInscricao;

    @NotNull(message = "Informe o fim do período de inscrição.")
    @Column(nullable = false)
    private LocalDateTime fimInscricao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @OneToMany(mappedBy = "atividade")
    private List<Inscricao> inscricoes = new ArrayList<>();

    protected Atividade() {
    }

    public Atividade(String titulo, TipoAtividade tipo, String ministrante, LocalDateTime inicio,
            LocalDateTime fim, BigDecimal cargaHoraria, Integer vagas,
            LocalDateTime inicioInscricao, LocalDateTime fimInscricao, Evento evento) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.ministrante = ministrante;
        this.inicio = inicio;
        this.fim = fim;
        this.cargaHoraria = cargaHoraria;
        this.vagas = vagas;
        this.inicioInscricao = inicioInscricao;
        this.fimInscricao = fimInscricao;
        associarEvento(evento);
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public TipoAtividade getTipo() {
        return tipo;
    }

    public void setTipo(TipoAtividade tipo) {
        this.tipo = tipo;
    }

    public String getMinistrante() {
        return ministrante;
    }

    public void setMinistrante(String ministrante) {
        this.ministrante = ministrante;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }

    public BigDecimal getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(BigDecimal cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public Integer getVagas() {
        return vagas;
    }

    public void setVagas(Integer vagas) {
        this.vagas = vagas;
    }

    public LocalDateTime getInicioInscricao() {
        return inicioInscricao;
    }

    public void setInicioInscricao(LocalDateTime inicioInscricao) {
        this.inicioInscricao = inicioInscricao;
    }

    public LocalDateTime getFimInscricao() {
        return fimInscricao;
    }

    public void setFimInscricao(LocalDateTime fimInscricao) {
        this.fimInscricao = fimInscricao;
    }

    public Evento getEvento() {
        return evento;
    }

    public List<Inscricao> getInscricoes() {
        return List.copyOf(inscricoes);
    }

    public void associarEvento(Evento evento) {
        Objects.requireNonNull(evento, "evento é obrigatório");
        if (this.evento == evento) {
            return;
        }
        if (this.evento != null) {
            this.evento.removerAtividade(this);
        }
        this.evento = evento;
        evento.adicionarAtividade(this);
    }
}
