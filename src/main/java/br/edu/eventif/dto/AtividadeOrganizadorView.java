package br.edu.eventif.dto;

import java.math.BigDecimal;

public record AtividadeOrganizadorView(
        Long id,
        String titulo,
        String tipo,
        String ministrante,
        String inicioFormatado,
        String fimFormatado,
        BigDecimal cargaHoraria,
        Integer vagas,
        String inicioInscricaoFormatado,
        String fimInscricaoFormatado) {
}
