package br.edu.eventif.exception;

public class AtividadeNaoEncontradaException extends RuntimeException {

    public AtividadeNaoEncontradaException(Long id) {
        super("Atividade não encontrada: " + id);
    }
}
