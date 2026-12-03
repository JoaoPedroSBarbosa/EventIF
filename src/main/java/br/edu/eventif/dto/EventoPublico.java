package br.edu.eventif.dto;

import java.util.List;
import br.edu.eventif.enums.StatusEvento;

public record EventoPublico(
        Long id,
        String titulo,
        String descricao,
        String local,
        String categoriaNome,
        StatusEvento status,
        String dataInicioIso,
        String dataInicioFormatada,
        String dataFimIso,
        String dataFimFormatada,
        List<AtividadePublica> atividades) {
}
