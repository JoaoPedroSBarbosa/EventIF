package br.edu.eventif.dto;

import br.edu.eventif.enums.StatusEvento;

public record EventoOrganizadorView(
        Long id,
        String titulo,
        String local,
        String dataInicioFormatada,
        String dataFimFormatada,
        StatusEvento status,
        long quantidadeAtividades) {
}
