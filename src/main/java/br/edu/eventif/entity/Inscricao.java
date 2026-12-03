package br.edu.eventif.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import br.edu.eventif.enums.StatusInscricao;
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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "inscricao", uniqueConstraints = @UniqueConstraint(
        name = "uk_inscricao_usuario_atividade", columnNames = { "usuario_id", "atividade_id" }))
public class Inscricao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private StatusInscricao status;

    @Column(nullable = false)
    private boolean presente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atividade_id", nullable = false)
    private Atividade atividade;

    protected Inscricao() {
    }

    public Inscricao(Usuario usuario, Atividade atividade, LocalDateTime dataHora) {
        this.usuario = Objects.requireNonNull(usuario, "usuario é obrigatório");
        this.atividade = Objects.requireNonNull(atividade, "atividade é obrigatória");
        this.dataHora = Objects.requireNonNull(dataHora, "dataHora é obrigatória");
        this.status = StatusInscricao.ATIVA;
        this.presente = false;
    }

    public void cancelar() {
        status = StatusInscricao.CANCELADA;
        presente = false;
    }

    public void reativar(LocalDateTime dataHora) {
        status = StatusInscricao.ATIVA;
        this.dataHora = Objects.requireNonNull(dataHora, "dataHora é obrigatória");
        presente = false;
    }

    public Long getId() { return id; }
    public LocalDateTime getDataHora() { return dataHora; }
    public StatusInscricao getStatus() { return status; }
    public boolean isPresente() { return presente; }
    public void setPresente(boolean presente) { this.presente = presente; }
    public Usuario getUsuario() { return usuario; }
    public Atividade getAtividade() { return atividade; }
}
