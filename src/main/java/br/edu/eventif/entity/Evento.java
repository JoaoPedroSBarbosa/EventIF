package br.edu.eventif.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import br.edu.eventif.enums.StatusEvento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "evento")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String titulo;

    @NotBlank
    @Column(nullable = false)
    private String descricao;

    @NotBlank
    @Column(nullable = false)
    private String local;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime dataInicio;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime dataFim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(32)")
    private StatusEvento status = StatusEvento.RASCUNHO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizador_id", nullable = false)
    private Usuario organizador;

    @OneToMany(mappedBy = "evento")
    private List<Atividade> atividades = new ArrayList<>();

    protected Evento() {
    }

    public Evento(String titulo, String descricao, String local, LocalDateTime dataInicio,
            LocalDateTime dataFim, Categoria categoria, Usuario organizador) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.local = local;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.organizador = Objects.requireNonNull(organizador, "organizador é obrigatório");
        associarCategoria(categoria);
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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDateTime dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDateTime getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDateTime dataFim) {
        this.dataFim = dataFim;
    }

    public StatusEvento getStatus() {
        return status;
    }

    public void setStatus(StatusEvento status) {
        this.status = Objects.requireNonNull(status, "status é obrigatório");
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void associarCategoria(Categoria categoria) {
        if (this.categoria == categoria) {
            return;
        }
        if (this.categoria != null) {
            this.categoria.removerEvento(this);
        }
        this.categoria = categoria;
        if (categoria != null) {
            categoria.registrarEvento(this);
        }
    }

    public Usuario getOrganizador() {
        return organizador;
    }

    public List<Atividade> getAtividades() {
        return List.copyOf(atividades);
    }

    public void adicionarAtividade(Atividade atividade) {
        Objects.requireNonNull(atividade, "atividade é obrigatória");
        if (!atividades.contains(atividade)) {
            atividades.add(atividade);
        }
        atividade.associarEvento(this);
    }

    void removerAtividade(Atividade atividade) {
        atividades.remove(atividade);
    }
}
