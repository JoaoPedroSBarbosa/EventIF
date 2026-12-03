package br.edu.eventif.dto;

import java.math.BigDecimal;

public record AtividadePublica(
        Long id,
        String titulo,
        String tipo,
        String ministrante,
        String inicioIso,
        String inicioFormatado,
        String fimIso,
        String fimFormatado,
        BigDecimal cargaHoraria,
        int vagas,
        long vagasRestantes) {
}
