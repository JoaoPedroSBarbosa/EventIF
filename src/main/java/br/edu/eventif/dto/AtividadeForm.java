package br.edu.eventif.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import br.edu.eventif.enums.TipoAtividade;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Digits;

public class AtividadeForm {

    private String titulo;
    @NotNull(message = "Selecione o tipo da atividade.")
    private TipoAtividade tipo;
    private String ministrante;

    @NotNull(message = "Informe a data e hora de início.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inicio;

    @NotNull(message = "Informe a data e hora de fim.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fim;

    @NotNull(message = "Informe a carga horária.")
    @Positive(message = "A carga horária deve ser positiva.")
    @Digits(integer = 3, fraction = 2, message = "Use no máximo três dígitos e duas casas decimais.")
    private BigDecimal cargaHoraria;

    @NotNull(message = "Informe a quantidade de vagas.")
    @Positive(message = "A quantidade de vagas deve ser positiva.")
    private Integer vagas;

    @NotNull(message = "Informe o início do período de inscrição.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inicioInscricao;

    @NotNull(message = "Informe o fim do período de inscrição.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fimInscricao;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public TipoAtividade getTipo() { return tipo; }
    public void setTipo(TipoAtividade tipo) { this.tipo = tipo; }
    public String getMinistrante() { return ministrante; }
    public void setMinistrante(String ministrante) { this.ministrante = ministrante; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFim() { return fim; }
    public void setFim(LocalDateTime fim) { this.fim = fim; }
    public BigDecimal getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(BigDecimal cargaHoraria) { this.cargaHoraria = cargaHoraria; }
    public Integer getVagas() { return vagas; }
    public void setVagas(Integer vagas) { this.vagas = vagas; }
    public LocalDateTime getInicioInscricao() { return inicioInscricao; }
    public void setInicioInscricao(LocalDateTime inicioInscricao) { this.inicioInscricao = inicioInscricao; }
    public LocalDateTime getFimInscricao() { return fimInscricao; }
    public void setFimInscricao(LocalDateTime fimInscricao) { this.fimInscricao = fimInscricao; }
}
