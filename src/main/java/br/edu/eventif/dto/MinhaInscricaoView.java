package br.edu.eventif.dto;

import br.edu.eventif.enums.StatusEvento;
import br.edu.eventif.enums.StatusInscricao;

public record MinhaInscricaoView(
        Long atividadeId,
        Long eventoId,
        String eventoTitulo,
        StatusEvento statusEvento,
        String atividadeTitulo,
        String inicioFormatado,
        String fimFormatado,
        StatusInscricao status,
        boolean cancelavel,
        boolean presente) {
}
