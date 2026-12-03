package br.edu.eventif.dto;

import br.edu.eventif.enums.StatusInscricao;

public record MinhaInscricaoView(
        Long atividadeId,
        String eventoTitulo,
        String atividadeTitulo,
        String inicioFormatado,
        String fimFormatado,
        StatusInscricao status,
        boolean cancelavel,
        boolean presente) {
}
