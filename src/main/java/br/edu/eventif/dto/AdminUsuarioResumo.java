package br.edu.eventif.dto;

import java.util.List;

public record AdminUsuarioResumo(Long id, String nome, String email, List<String> perfis, boolean ativo) {

    public AdminUsuarioResumo {
        perfis = List.copyOf(perfis);
    }
}
