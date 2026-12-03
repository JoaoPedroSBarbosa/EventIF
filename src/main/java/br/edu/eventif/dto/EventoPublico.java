package br.edu.eventif.dto;

import java.util.List;

public record EventoPublico(
        Long id,
        String titulo,
        String descricao,
        String local,
        String categoriaNome,
        String dataInicioIso,
        String dataInicioFormatada,
        String dataFimIso,
        String dataFimFormatada,
        List<AtividadePublica> atividades) {
}
