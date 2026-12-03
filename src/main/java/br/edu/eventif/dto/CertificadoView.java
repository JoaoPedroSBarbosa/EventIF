package br.edu.eventif.dto;

import java.math.BigDecimal;

public record CertificadoView(
        String participanteNome,
        String eventoTitulo,
        BigDecimal cargaHorariaTotal) {
}
